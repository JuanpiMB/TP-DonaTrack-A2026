package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPendiente;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionPendiente;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionPendienteDTO;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionPendienteDTO.BienPendienteDTO;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DonacionPendienteService {
	private final DonacionPendienteRepository donacionPendienteRepository;
	private final DonanteRepository donanteRepository;
	private final SubcategoriaRepository subcategoriaRepository;
	private final DonacionService donacionService;

	public DonacionPendienteService(DonacionPendienteRepository donacionPendienteRepository, DonanteRepository donanteRepository, SubcategoriaRepository subcategoriaRepository, DonacionService donacionService){
		this.donacionPendienteRepository = donacionPendienteRepository;
		this.donanteRepository = donanteRepository;
		this.subcategoriaRepository = subcategoriaRepository;
		this.donacionService = donacionService;
	}

	@Transactional
	public DonacionPendienteDTO cargar(DonacionRequest request) {
		donacionService.validarDonacionBody(request);
		Donante donante = donanteRepository.findById(request.getDonanteId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "El donante no fue encontrado"));

		List<BienPendiente> bienes = new ArrayList<>();
		for (BienADonar item : request.getItems()) {
			bienes.add(aBienPendiente(item));
		}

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

	private BienPendiente aBienPendiente(BienADonar item) {
		Bien bien = item.getBien();
		if (bien == null || bien.getSubcategoria() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada bien debe tener una subcategoría");
		}
		Subcategoria subcategoria = subcategoriaRepository.findByNombre(bien.getSubcategoria().getNombre())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.BAD_REQUEST, "La subcategoría no existe"));
		bien.setSubcategoria(subcategoria);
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
						item.getFechaDeVencimiento()))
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
