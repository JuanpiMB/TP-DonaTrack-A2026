package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.SeparadorDonaciones;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.TransicionInvalidaException;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.TransicionadorEstados;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionDeDonanteDTO;
import ar.edu.utn.frba.dds.donaciones.repositories.*;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.events.DonacionRegistradaEvent;
import ar.edu.utn.frba.dds.donaciones.events.DonacionResultanteCambioEstadoEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.*;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionDeDonanteDTO;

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
	private final SubcategoriaService subcategoriaService;
	private final ValidadorSolicitudes validadorSolicitudes;
	private final DonacionResultanteRepository donacionResultanteRepository;
	private final TransicionadorEstados transicionador;
	private final PropuestaRepository propuestaRepository;
	private final FotoService fotoService;
	private final SeparadorDonaciones separadorDonaciones;

	public DonacionService(
			DonacionRepository donacionRepository,
			DonanteRepository donanteRepository,
			SubcategoriaService subcategoriaService,
			ApplicationEventPublisher publisher,
			DonacionResultanteRepository donacionResultanteRepository,
			TransicionadorEstados transicionador,
			PropuestaRepository propuestaRepository,
			ValidadorSolicitudes validadorSolicitudes,
			FotoService fotoService,
			SeparadorDonaciones separadorDonaciones) {
		this.fotoService = fotoService;
		this.separadorDonaciones = separadorDonaciones;
		this.donacionRepository = donacionRepository;
		this.donanteRepository = donanteRepository;
		this.subcategoriaService = subcategoriaService;
		this.validadorSolicitudes = validadorSolicitudes;
		this.eventPublisher = publisher;
		this.donacionResultanteRepository = donacionResultanteRepository;
		this.transicionador = transicionador;
		this.propuestaRepository = propuestaRepository;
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
		return crearDonacion(request, Map.of());
	}

	@Transactional
	public Donacion crearDonacion(DonacionRequest request, Map<Integer, FotoSubida> fotosPorBien) {
		this.validarDonacionBody(request);
		Donante donante = this.donanteRepository.findById(request.getDonanteId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "El donante no fue encontrado"));


		Donacion donacion = new Donacion(donante, request.getItems());
		donacion.setDescripcionGeneral(request.descripcionGeneral());
		for (int i = 0; i < donacion.getBienesDonados().size(); i++) {
			BienADonar item = donacion.getBienesDonados().get(i);
			item.setDonacion(donacion);
			Bien bien = item.getBien();
			bien.setSubcategoria(subcategoriaService.resolverReferencia(
					bien.getSubcategoria(), "items[" + i + "].bien.subcategoria"));
		}
		fotoService.guardarFotosDeBienes(fotosPorBien, donacion.getBienesDonados().size()).forEach((indice, url) ->
				donacion.getBienesDonados().get(indice).getBien().setFoto(url));
		donacion.setBienesDonados(separadorDonaciones.agruparBienes(donacion.getBienesDonados()));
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

	@Transactional
	public Donacion eliminarDonacion(UUID idDonacion){
		if(idDonacion == null)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a 0");

		Donacion donacion = donacionRepository.findById(idDonacion)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación no fue encontrada"));

		validarEliminarDonacion(donacion);

		// Se borra de afuera hacia adentro: las propuestas apuntan a las resultantes, y las
		// resultantes a los BienADonar que borra el cascade de Donacion (id_bien_a_donar NOT NULL).
		// Se sacan de la colección antes: si no, el cascade ALL de donacionesResultantes las vuelve
		// a persistir en el flush y Hibernate cancela su borrado.
		List<DonacionResultante> resultantes = new ArrayList<>(donacion.getDonacionesResultantes());
		donacion.getDonacionesResultantes().clear();

		for (DonacionResultante resultante : resultantes) {
			propuestaRepository.deleteAll(
					propuestaRepository.findByIdDonacionResultante(resultante.getId_donacion_resultante()));
			donacionResultanteRepository.delete(resultante);
		}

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


	// DONACIONES ASIGNADAS A UNA ENTIDAD BENEFICIARIA

	@Transactional
	public List<DonacionAsignadaDTO> obtenerDonacionesAsignadasPorEntidad(
			UUID idEntidad) {

		validarId(idEntidad);

		return propuestaRepository
				.buscarPorEntidadYEstado(
						idEntidad,
						EstadoPropuesta.CONFIRMADA
				)
				.stream()
				.filter(propuesta ->
						propuesta.getDonacion() != null
								&& propuesta.getEntidadFinal() != null
				)
				.map(propuesta ->
						aDonacionAsignadaDTO(
								propuesta.getDonacion(),
								propuesta.getEntidadFinal()
						)
				)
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

		Subcategoria subcategoria = resultante.getSubcategoria();
		String nombreSubcategoria = subcategoria != null ? subcategoria.getNombre() : null;
		String nombreCategoria = (subcategoria != null && subcategoria.getCategoria() != null)
				? subcategoria.getCategoria().getNombre()
				: null;

		return new DonacionAsignadaDTO(
				resultante.getId_donacion_resultante(),
				descripcion,
				cantidadTotal,
				pesoTotal,
				volumenTotal,
				entidad.getId_entidad_beneficiaria(),
				entidad.getDireccion(),
				entidad.getLatitud(),
				entidad.getLongitud(),
				resultante.getEstado(),
				nombreSubcategoria,
				nombreCategoria,
				resultante.getHistorialEstados().stream()
						.map(cambio -> new DonacionAsignadaDTO.CambioEstado(
								cambio.getEstadoAnterior(),
								cambio.getEstadoCambiado(),
								cambio.getFechaCambio(),
								cambio.getMotivo()))
						.toList()
		);
	}

	@Transactional
	public DonacionResultante aplicarCambioEstado(UUID idDonacionResultante, UUID idUsuario, String nuevoEstado, String motivo) {
		DonacionResultante resultante = donacionResultanteRepository.findById(idDonacionResultante)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		boolean cambio;
		try {
			cambio = transicionador.transicionar(resultante, parsearEstado(nuevoEstado), idUsuario, motivo);
		} catch (TransicionInvalidaException excepcion) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, excepcion.getMessage());
		}

		// Un pedido repetido con el mismo estado no es un cambio: no se vuelve a avisar
		if (cambio) {
			eventPublisher.publishEvent(new DonacionResultanteCambioEstadoEvent(resultante));
		}
		return resultante;
	}

	private EstadoDonacion parsearEstado(String nuevoEstado) {
		try {
			return EstadoDonacion.valueOf(nuevoEstado);
		} catch (IllegalArgumentException | NullPointerException excepcion) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "El estado " + nuevoEstado + " no existe");
		}
	}

	@Transactional
	public List<DonacionDeDonanteDTO> obtenerDonacionesDeDonante(UUID idDonante) {
		List<DonacionDeDonanteDTO> filas = new ArrayList<>();
		for(Donacion donacion: donacionRepository.findByDonanteAsociado_IdOrderByFechaDonacionDesc(idDonante)){
			for(DonacionResultante resultante: donacion.getDonacionesResultantes()){
				filas.add(aDonacionDeDonanteDTO(donacion, resultante));
			}
		}
		return filas;
	}

	private DonacionDeDonanteDTO aDonacionDeDonanteDTO(Donacion donacion, DonacionResultante resultante) {
		BienADonar bienAdonar = resultante.getBienADonar();
		Subcategoria subcategoria = resultante.getSubcategoria();

		EntidadBeneficiaria entidad = propuestaRepository
				.findByIdDonacionResultante(resultante.getId_donacion_resultante()).stream()
				.filter(propuesta->propuesta.getEstado() == EstadoPropuesta.CONFIRMADA)
				.map(PropuestaAsignacion::getEntidadFinal)
				.filter(Objects::nonNull)
				.findFirst()
				.orElse(null);

	return new DonacionDeDonanteDTO(
			resultante.getId_donacion_resultante(),
			subcategoria.getCategoria().getNombre(),
			subcategoria.getNombre(),
			bienAdonar.getBien().getDescripcion(),
			bienAdonar.getCantidad(),
			bienAdonar.getBien().getUnidad(),
			resultante.getEsUsado(),
			resultante.getEstado().name(),
			entidad != null ? entidad.getId_entidad_beneficiaria() : null,
			entidad != null ? entidad.getRazonSocial() : null,
			donacion.getFechaDonacion()
	);
	}

	/* ----------------------------------------------------------------------------------------
	   --------------------------------VALIDACIONES--------------------------------------------
	   ---------------------------------------------------------------------------------------- */

	public void validarDonacionBody(DonacionRequest donacion) {
		validadorSolicitudes.validarDonacion(donacion);
	}

	private void validarId(UUID id) {
		if (id == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a cero");
		}
	}

	private void validarEliminarDonacion(Donacion donacion) {
		for ( DonacionResultante donacionResultante:donacion.getDonacionesResultantes())
		{
			if(donacionResultante.getEstado() != EstadoDonacion.EN_DEPOSITO){
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"No se puede eliminar la donación: tiene una resultante en estado "
								+ donacionResultante.getEstado() + " (solo se eliminan donaciones en depósito)");
			}
		}
	}

	public void validarQueDonacionSeaSuyo(UUID idDonante, String correo){
		boolean esSuyo = donanteRepository.findByEmail(correo, TipoContacto.EMAIL)
				.map(donante -> donante.getId().equals(idDonante))
				.orElse(false);
		if(!esSuyo){
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede acceder a donaciones de otros donantes");
		}
	}

	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}
}
