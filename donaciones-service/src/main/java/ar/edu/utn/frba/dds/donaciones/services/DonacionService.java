package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.*;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.events.DonacionRegistradaEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.*;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import java.util.Objects;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DonacionService {
	private final ApplicationEventPublisher eventPublisher;
	private final DonacionRepository donacionRepository;
	private final DonanteRepository donanteRepository;
	private final PropuestaRepository propuestaRepository;
	private final SubcategoriaRepository subcategoriaRepository;
	private final BienRepository bienRepository;

	public DonacionService(DonacionRepository donacionRepository, DonanteRepository donanteRepository, PropuestaRepository propuestaRepository, SubcategoriaRepository subcategoriaRepository, BienRepository bienRepository, ApplicationEventPublisher publisher){
		this.donacionRepository = donacionRepository;
        this.donanteRepository = donanteRepository;
        this.propuestaRepository = propuestaRepository;
		this.subcategoriaRepository = subcategoriaRepository;
		this.bienRepository = bienRepository;
		this.eventPublisher = publisher;
	}

	public List<Donacion> obtenerDonaciones() {
		return donacionRepository.findAll();
	}

	@Transactional
	public Donacion crearDonacion(DonacionRequest request) {
		this.validarDonacionBody(request);
		Donante donante = this.donanteRepository.findById(request.getDonanteId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "El donante no fue encontrado"));


		Donacion donacion = new Donacion(donante, request.getItems());
		for (BienADonar item : donacion.getBienesDonados()) {
			item.setDonacion(donacion);

			Bien bien = item.getBien();
			if (bien != null) {
				if (bien.getSubcategoria() != null) {
					Subcategoria subcat = subcategoriaRepository.findByNombre(bien.getSubcategoria().getNombre())
							.orElseGet(() -> subcategoriaRepository.save(bien.getSubcategoria()));
					bien.setSubcategoria(subcat);
				}

				bienRepository.save(bien);
				item.setBien(bien);
			}
		}

		eventPublisher.publishEvent(new DonacionRegistradaEvent(donacion));
		Donacion donacionGuardada = donacionRepository.save(donacion);
		return donacionGuardada;
	}

	/*public Donacion modificarDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donante donante = this.donanteRepository.getById(request.getDonanteId());
		Donacion donacion = new Donacion(donante, request.getItems());
		return donacionRepository.modificarDonacion(donacion);
	}*/

	public Donacion eliminarDonacion(UUID idDonacion){
		if(idDonacion == null)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a 0");

		Donacion donacion = donacionRepository.findById(idDonacion)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación no fue encontrada"));

		donacionRepository.delete(donacion);
		return donacion;
	}

	public List<DonacionAsignadaDTO> obtenerDonacionesAsignadas() {
		Map<UUID, EntidadBeneficiaria> entidadPorDonacion = propuestaRepository.obtenerPropuestas().stream()
				.filter(propuesta -> propuesta.getEstado() == EstadoPropuesta.CONFIRMADA)
				.filter(propuesta -> propuesta.getEntidadFinal() != null)
				.collect(Collectors.toMap(
						propuesta -> propuesta.getDonacion().getId_donacion_resultante(),
						propuesta -> propuesta.getEntidadFinal(),
						(unaEntidad, otraEntidad) -> unaEntidad));

		return donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(resultante -> resultante.getEstado() == EstadoDonacion.ASIGNACION_REALIZADA)
				.filter(resultante -> entidadPorDonacion.containsKey(resultante.getId_donacion_resultante()))
				.map(resultante -> aDonacionAsignadaDTO(resultante, entidadPorDonacion.get(resultante.getId_donacion_resultante())))
				.toList();
	}

	private DonacionAsignadaDTO aDonacionAsignadaDTO(DonacionResultante resultante, EntidadBeneficiaria entidad) {

		// 1. Sumar la cantidad total de todos los bienes en la donación resultante
		int cantidadTotal = resultante.getBienesADonar().stream()
				.mapToInt(b -> b.getCantidad() != null ? b.getCantidad() : 0)
				.sum();

		// 2. Calcular el peso total acumulado (pesoKg * cantidad de cada bien)
		boolean tienePesos = resultante.getBienesADonar().stream()
				.anyMatch(b -> b.getBien() != null && b.getBien().getPesoKg() != null);

		Double pesoTotal = tienePesos ? resultante.getBienesADonar().stream()
										.filter(b -> b.getBien() != null && b.getBien().getPesoKg() != null && b.getCantidad() != null)
										.mapToDouble(b -> b.getBien().getPesoKg() * b.getCantidad())
										.sum() : null;

		// 3. Calcular el volumen total acumulado (volumenM3 * cantidad de cada bien)
		boolean tieneVolumenes = resultante.getBienesADonar().stream()
				.anyMatch(b -> b.getBien() != null && b.getBien().getVolumenM3() != null);

		Double volumenTotal = tieneVolumenes ? resultante.getBienesADonar().stream()
											   .filter(b -> b.getBien() != null && b.getBien().getVolumenM3() != null && b.getCantidad() != null)
											   .mapToDouble(b -> b.getBien().getVolumenM3() * b.getCantidad())
											   .sum() : null;

		// 4. Concatenar las descripciones distintas de los bienes cargados (ej: "Mandarina Criolla, Mandarina Satsuma")
		String descripcion = resultante.getBienesADonar().stream()
				.map(b -> b.getBien() != null ? b.getBien().getDescripcion() : null)
				.filter(Objects::nonNull)
				.distinct()
				.collect(Collectors.joining(", "));

		// Fallback: si no hay descripción en los bienes, usa el nombre de la subcategoría
		if (descripcion.isBlank() && resultante.getSubcategoria() != null) {
			descripcion = resultante.getSubcategoria().getNombre();
		}

		return new DonacionAsignadaDTO(
				resultante.getId_donacion_resultante(),
				descripcion,
				cantidadTotal,
				pesoTotal,
				volumenTotal,
				entidad.getId_entidad_beneficiaria(),
				entidad.getDireccion(),
				entidad.getLatitud(),
				entidad.getLongitud()
		);
	}

	public void aplicarCambioEstado(UUID idDonacionResultante,UUID idUsuario, String nuevoEstado, String motivo) {
		DonacionResultante resultante = donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getId_donacion_resultante().equals(idDonacionResultante))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoAnterior = resultante.getEstado();
		EstadoDonacion estadoNuevo = EstadoDonacion.valueOf(nuevoEstado);

		resultante.setEstado(estadoNuevo);

		if (resultante.getHistorialEstados() == null) {
			resultante.setHistorialEstados(new ArrayList<>());
		}
		resultante.agregarEstadoAlHistorial(new HistorialEstados(
				estadoAnterior, estadoNuevo, new Date(), idUsuario, motivo));
	}

	public void marcarListaParaEntregar(UUID idDonacion, UUID usuario) {
		DonacionResultante resultante = donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getId_donacion_resultante().equals(idDonacion))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoAnterior = resultante.getEstado();
		resultante.setEstado(EstadoDonacion.LISTA_PARA_EMTREGAR);
		resultante.agregarEstadoAlHistorial(new HistorialEstados(
				estadoAnterior, EstadoDonacion.LISTA_PARA_EMTREGAR, new Date(),usuario,
				"Ruta asignada por el planificador de rutas"));
	}

	public void validarDonacionBody(DonacionRequest donacion) {
		if (donacion.getDonanteId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
		}

		if(donacion.getItems().size() <= 0 || donacion.getItems() == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad de items a donar debe ser mayor a cero");
		}
	}

	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}
}
