package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.*;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.TransicionInvalidaException;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.TransicionadorEstados;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.events.DonacionRegistradaEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.*;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;

import java.util.stream.Collectors;

import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class DonacionService {
	private final ApplicationEventPublisher eventPublisher;
	private final DonacionRepository donacionRepository;
	private final DonanteRepository donanteRepository;
	private final SubcategoriaRepository subcategoriaRepository;
	private final DonacionResultanteRepository donacionResultanteRepository;
	private final PropuestaRepository propuestaRepository;

	public DonacionService(DonacionRepository donacionRepository, DonanteRepository donanteRepository, SubcategoriaRepository subcategoriaRepository, DonacionResultanteRepository donacionResultanteRepository, PropuestaRepository propuestaRepository, ApplicationEventPublisher publisher){
		this.donacionRepository = donacionRepository;
        this.donanteRepository = donanteRepository;
		this.subcategoriaRepository = subcategoriaRepository;
		this.donacionResultanteRepository = donacionResultanteRepository;
		this.propuestaRepository = propuestaRepository;
		this.eventPublisher = publisher;
	}

	public List<Donacion> obtenerDonaciones() {
		return donacionRepository.findAll();
	}

	public Donacion buscarDonacionPorId(UUID id) {
		validarId(id);
		return donacionRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donacion no fue encontrada"));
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

				item.setBien(bien);
			}
		}
		Donacion donacionGuardada = donacionRepository.save(donacion);
		eventPublisher.publishEvent(new DonacionRegistradaEvent(donacion));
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

	@Transactional
	public List<DonacionAsignadaDTO> obtenerDonacionesAsignadas() {
		Map<UUID, EntidadBeneficiaria> entidadPorDonacion = propuestaRepository.findAll().stream()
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

		BienADonar bienADonar = resultante.getBienADonar();

		// 1. Cantidad tomada directamente del único bien
		int cantidadTotal = (bienADonar != null && bienADonar.getCantidad() != null)
				? bienADonar.getCantidad()
				: 0;

		// 2. Peso total (pesoKg * cantidad)
		Double pesoTotal = null;
		if (bienADonar != null && bienADonar.getBien() != null && bienADonar.getBien().getPesoKg() != null) {
			pesoTotal = bienADonar.getBien().getPesoKg() * cantidadTotal;
		}

		// 3. Volumen total (volumenM3 * cantidad)
		Double volumenTotal = null;
		if (bienADonar != null && bienADonar.getBien() != null && bienADonar.getBien().getVolumenM3() != null) {
			volumenTotal = bienADonar.getBien().getVolumenM3() * cantidadTotal;
		}

		// 4. Descripción del bien individual (o fallback al nombre de la subcategoría)
		String descripcion = (bienADonar != null && bienADonar.getBien() != null)
				? bienADonar.getBien().getDescripcion()
				: null;

		if ((descripcion == null || descripcion.isBlank()) && resultante.getSubcategoria() != null) {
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

	@Transactional
	public DonacionResultante aplicarCambioEstado(UUID idDonacionResultante, UUID idUsuario, String nuevoEstado, String motivo) {
		DonacionResultante resultante = donacionResultanteRepository.findById(idDonacionResultante)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoNuevo = parsearEstado(nuevoEstado);

		try {
			TransicionadorEstados.transicionar(resultante, estadoNuevo, idUsuario, motivo);
		} catch (TransicionInvalidaException e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
		}

		return resultante;
	}

	private EstadoDonacion parsearEstado(String nuevoEstado) {
		try {
			return EstadoDonacion.valueOf(nuevoEstado.trim().toUpperCase());
		} catch (IllegalArgumentException | NullPointerException e) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El estado '" + nuevoEstado + "' no es válido. Estados posibles: "
							+ Arrays.toString(EstadoDonacion.values()));
		}
	}

	public void marcarListaParaEntregar(UUID idDonacion, UUID usuario) {
		DonacionResultante resultante = donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getId_donacion_resultante().equals(idDonacion))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoAnterior = resultante.getEstado();
		resultante.setEstado(EstadoDonacion.LISTA_PARA_ENTREGAR);
		resultante.agregarEstadoAlHistorial(new HistorialEstados(
				estadoAnterior, EstadoDonacion.LISTA_PARA_ENTREGAR, new Date(),usuario,
				"Ruta asignada por el planificador de rutas"));
	}

	/* ----------------------------------------------------------------------------------------
	   --------------------------------VALIDACIONES--------------------------------------------
	   ---------------------------------------------------------------------------------------- */

	public void validarDonacionBody(DonacionRequest donacion) {
		if (donacion.getDonanteId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
		}

		if(donacion.getItems().size() <= 0 || donacion.getItems() == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad de items a donar debe ser mayor a cero");
		}
	}

	private void validarId(UUID id) {
		if (id == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a cero");
		}
	}

	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}
}
