package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPendiente;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionPendiente;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionPendienteDTO;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionPendienteDTO.BienPendienteDTO;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DonacionPendienteService {
	private final DonacionPendienteRepository donacionPendienteRepository;
	private final DonanteRepository donanteRepository;
	private final SubcategoriaService subcategoriaService;
	private final DonacionService donacionService;
	private final FotoService fotoService;

	public DonacionPendienteService(
			DonacionPendienteRepository donacionPendienteRepository,
			DonanteRepository donanteRepository,
			SubcategoriaService subcategoriaService,
			DonacionService donacionService,
			FotoService fotoService) {
		this.fotoService = fotoService;
		this.donacionPendienteRepository = donacionPendienteRepository;
		this.donanteRepository = donanteRepository;
		this.subcategoriaService = subcategoriaService;
		this.donacionService = donacionService;
	}

	@Transactional
	public DonacionPendienteDTO cargar(DonacionRequest request) {
		return cargar(request, Map.of());
	}

	// Las fotos se suben al cargarla: viajan en el Bien y pasan tal cual a la donación al aceptarla
	@Transactional
	public DonacionPendienteDTO cargar(DonacionRequest request, Map<Integer, FotoSubida> fotosPorBien) {
		donacionService.validarDonacionBody(request);
		Donante donante = donanteRepository.findById(request.getDonanteId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "El donante no fue encontrado"));

		List<BienPendiente> bienes = new ArrayList<>();
		for (int i = 0; i < request.getItems().size(); i++) {
			bienes.add(aBienPendiente(request.getItems().get(i), i));
		}
		fotoService.guardarFotosDeBienes(fotosPorBien, bienes.size()).forEach((indice, url) ->
				bienes.get(indice).getBien().setFoto(url));

		DonacionPendiente pendiente = new DonacionPendiente(donante, request.descripcionGeneral(), bienes);
		return aDTO(donacionPendienteRepository.save(pendiente));
	}

	@Transactional
	public List<DonacionPendienteDTO> obtenerTodas() {
		return donacionPendienteRepository.findAllByOrderByFechaCargaAsc().stream()
				.map(this::aDTO)
				.toList();
	}

	@Transactional
	public List<DonacionPendienteDTO> obtenerDeDonante(String correo) {
		return donanteRepository.findByEmail(correo, TipoContacto.EMAIL)
				.map(donante -> donacionPendienteRepository.findByDonante_IdOrderByFechaCargaAsc(donante.getId()))
				.orElse(List.of())
				.stream()
				.map(this::aDTO)
				.toList();
	}

	// Los bienes llegaron al depósito: recién acá nace la donación (EN_DEPOSITO, segmentada y con sus eventos)
	@Transactional
	public Donacion aceptar(UUID id) {
		DonacionPendiente pendiente = buscar(id);
		Donacion donacion = donacionService.crearDonacion(new DonacionRequest(
				pendiente.getDonante().getId(),
				pendiente.aBienesADonar(),
				pendiente.getDescripcionGeneral()));
		donacionPendienteRepository.delete(pendiente);
		return donacion;
	}

	@Transactional
	public void rechazar(UUID id) {
		donacionPendienteRepository.delete(buscar(id));
	}

	private DonacionPendiente buscar(UUID id) {
		return donacionPendienteRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación pendiente no fue encontrada"));
	}

	private BienPendiente aBienPendiente(BienADonar item, int indice) {
		Bien bien = item.getBien();
		bien.setSubcategoria(subcategoriaService.resolverReferencia(
				bien.getSubcategoria(), "items[" + indice + "].bien.subcategoria"));
		return new BienPendiente(item);
	}

	private DonacionPendienteDTO aDTO(DonacionPendiente pendiente) {
		Donante donante = pendiente.getDonante();
		String nombre = donante.getRazonSocial() != null ? donante.getRazonSocial() : donante.getNombre();

		List<BienPendienteDTO> bienes = pendiente.getBienes().stream()
				.map(item -> new BienPendienteDTO(
						item.getBien().getDescripcion(),
						item.getBien().getSubcategoria().getCategoria().getNombre(),
						item.getBien().getSubcategoria().getNombre(),
						item.getCantidad(),
						item.getBien().getUnidad(),
						item.getEsUsado(),
						item.getFechaDeVencimiento(),
						item.getBien().getFoto()))
				.toList();

		return new DonacionPendienteDTO(
				pendiente.getIdDonacionPendiente(),
				donante.getId(),
				nombre,
				pendiente.getDescripcionGeneral(),
				pendiente.getFechaCarga(),
				bienes);
	}
}
