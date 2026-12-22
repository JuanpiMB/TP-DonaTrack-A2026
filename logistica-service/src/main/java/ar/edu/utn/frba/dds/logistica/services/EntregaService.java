package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.logistica.domain.donacion.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.entrega.EntregaNoEnTrasladoException;
import ar.edu.utn.frba.dds.logistica.domain.entrega.EntregaSinFotosException;
import ar.edu.utn.frba.dds.logistica.domain.entrega.HistorialEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.ruta.Ruta;
import ar.edu.utn.frba.dds.logistica.pubs.PublicadorCambioEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.repositories.*;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.requests.EntregaRequest;
import ar.edu.utn.frba.dds.logistica.responses.EntregaActivaResponse;
import ar.edu.utn.frba.dds.logistica.responses.EntregaRecibidaResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;

@Service
public class EntregaService {
	private final RutaRepository rutaRepository;
	private final EntregaRepository entregaRepository;
	private final CamionRepository camionRepository;
	private final DonacionAsignadaRepository donacionesAsignadas;
	private final PosicionCamionRepository posicionCamionRepository;
	private final PublicadorEventosDeNotificacion publicadorEventos;
	private final PublicadorCambioEstadoDonacion publicadorCambioEstado;
	private final FotoService fotoService;
	private final String adminEmail;
	private final String adminNombre;
	private final EntregaActivaResponse.Origen deposito;

	public EntregaService(
			RutaRepository rutaRepository,
			EntregaRepository entregaRepository,
			CamionRepository camionRepository,
			DonacionAsignadaRepository donacionesAsignadas,
			PosicionCamionRepository posicionCamionRepository,
			PublicadorEventosDeNotificacion publicadorEventos,
			PublicadorCambioEstadoDonacion publicadorCambioEstado,
			FotoService fotoService,
			@Value("${donatrack.admin.email}") String adminEmail,
			@Value("${donatrack.admin.nombre}") String adminNombre,
			@Value("${route-generator.warehouse.address}") String depositoNombre,
			@Value("${route-generator.warehouse.latitude}") Double depositoLatitud,
			@Value("${route-generator.warehouse.longitude}") Double depositoLongitud
	) {
		this.rutaRepository = rutaRepository;
		this.entregaRepository = entregaRepository;
		this.camionRepository = camionRepository;
		this.donacionesAsignadas = donacionesAsignadas;
		this.posicionCamionRepository = posicionCamionRepository;
		this.publicadorEventos = publicadorEventos;
		this.publicadorCambioEstado = publicadorCambioEstado;
		this.fotoService = fotoService;
		this.adminEmail = adminEmail;
		this.adminNombre = adminNombre;
		this.deposito = new EntregaActivaResponse.Origen(
				depositoNombre,
				depositoLatitud,
				depositoLongitud
		);
	}

	public List<Entrega> obtenerEntregas() {
		return entregaRepository.obtenerEntregas();
	}

	public Entrega obtenerEntrega(UUID idEntrega) {
		validarId(idEntrega);
		return entregaRepository.buscarEntregaPorId(idEntrega);
	}

	public List<EntregaRecibidaResponse> obtenerEntregasRecibidas() {
		List<Entrega> entregas = entregaRepository.buscarPorEstado(EstadoEntrega.RECIBIDA);
		List<UUID> idsDonaciones = entregas.stream()
				.flatMap(entrega -> idsDonacionesDe(entrega).stream())
				.toList();
		Map<UUID, DonacionAsignadaLogistica> donaciones = donacionesAsignadas
				.buscarPorIds(idsDonaciones)
				.stream()
				.collect(Collectors.toMap(
						DonacionAsignadaLogistica::getIdDonacionResultante,
						Function.identity()
				));

		return entregas.stream()
				.map(entrega -> entregaRecibida(entrega, donaciones))
				.flatMap(Optional::stream)
				.toList();
	}

	public List<EntregaActivaResponse> obtenerEntregasActivas(UUID idEntidad) {
		List<Entrega> entregas = entregaRepository.buscarPorEstado(EstadoEntrega.EN_TRASLADO).stream()
				.filter(entrega -> idEntidad.equals(entrega.getIdEntidadBeneficiaria()))
				.toList();
		List<UUID> idsDonaciones = entregas.stream()
				.flatMap(entrega -> idsDonacionesDe(entrega).stream())
				.toList();
		Map<UUID, DonacionAsignadaLogistica> donaciones = donacionesAsignadas
				.buscarPorIds(idsDonaciones)
				.stream()
				.collect(Collectors.toMap(
						DonacionAsignadaLogistica::getIdDonacionResultante,
						Function.identity()
				));

		return entregasActivas(entregas, donaciones);
	}

	public List<EntregaActivaResponse> obtenerEntregasActivasDeDonante(UUID idDonante) {
		Map<UUID, DonacionAsignadaLogistica> donaciones = donacionesAsignadas
				.buscarPorDonante(idDonante)
				.stream()
				.collect(Collectors.toMap(
						DonacionAsignadaLogistica::getIdDonacionResultante,
						Function.identity()
				));
		List<Entrega> entregas = entregaRepository.buscarPorEstado(EstadoEntrega.EN_TRASLADO).stream()
				.filter(entrega -> idsDonacionesDe(entrega).stream().anyMatch(donaciones::containsKey))
				.toList();

		return entregasActivas(entregas, donaciones);
	}

	private List<EntregaActivaResponse> entregasActivas(
			List<Entrega> entregas,
			Map<UUID, DonacionAsignadaLogistica> donaciones
	) {
		Map<UUID, PosicionCamion> ultimasPosiciones = entregas.stream()
				.map(Entrega::getIdRuta)
				.filter(Objects::nonNull)
				.distinct()
				.map(posicionCamionRepository::ultimaPosicion)
				.filter(Objects::nonNull)
				.collect(Collectors.toMap(
						PosicionCamion::getIdRuta,
						Function.identity()
				));

		return entregas.stream()
				.map(entrega -> entregaActiva(entrega, donaciones, ultimasPosiciones))
				.toList();
	}

	public Entrega crearEntrega(EntregaRequest request) {
		validarRequestCreacion(request);

		Entrega entrega = construirEntregaDesdeRequest(request, null);
		entrega.setHistorial(generarHistorialInicial(request.estadoEntrega()));

		return entregaRepository.guardarEntrega(entrega);
	}

	public Entrega modificarEntrega(UUID idEntrega, EntregaRequest request) {
		validarId(idEntrega);
		validarRequestModificacion(request);

		Entrega entregaExistente = entregaRepository.buscarEntregaPorId(idEntrega);
		Entrega entregaModificada = construirEntregaDesdeRequest(request, idEntrega);

		if (entregaExistente.getHistorial() == null) {
			entregaModificada.setHistorial(new ArrayList<>());
		} else {
			entregaModificada.setHistorial(entregaExistente.getHistorial());
		}

		if (!entregaExistente.getEstadoEntrega().equals(request.estadoEntrega())) {
			entregaModificada.getHistorial().add(
					new HistorialEstadoEntrega(request.estadoEntrega(), LocalDateTime.now())
			);
		}

		return entregaRepository.modificarEntrega(entregaModificada);
	}

	public Entrega eliminarEntrega(UUID idEntrega) {
		validarId(idEntrega);
		return entregaRepository.eliminarEntrega(idEntrega);
	}

	public Entrega confirmarRecepcion(UUID idEntrega, List<String> fotos) {
		validarId(idEntrega);

		Entrega entrega = entregaRepository.buscarEntregaPorId(idEntrega);
		List<String> fotosSeguras = fotos != null ? fotos : new ArrayList<>();

		try {
			entrega.confirmarRecepcion(fotosSeguras);
		} catch (EntregaNoEnTrasladoException e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
		} catch (EntregaSinFotosException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
		}
		entregaRepository.modificarEntrega(entrega);

		marcarDonacionesComoEntregadas(entrega);
		publicarNotificacionEntregaExitosaParaEntidad(entrega);
		publicarNotificacionesEntregaExitosaParaDonantes(entrega);
		cerrarRutaSiTermino(entrega);
		return entrega;
	}

	public Entrega marcarEntregaNoSatisfactoria(
			UUID idEntrega,
			String motivo,
			Boolean replanificable
	) {
		validarId(idEntrega);

		if (motivo == null || motivo.isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El motivo de la entrega no satisfactoria es obligatorio"
			);
		}

		Entrega entrega = entregaRepository.buscarEntregaPorId(idEntrega);
		try {
			entrega.marcarNoRecibida(motivo);
		} catch (EntregaNoEnTrasladoException e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
		}
		entregaRepository.modificarEntrega(entrega);

		marcarDonacionesComoEntregaFallida(entrega, motivo);
		publicarNotificacionEntregaFallidaParaEntidad(entrega, motivo, replanificable);
		publicarNotificacionesEntregaFallidaParaDonantes(entrega, motivo, replanificable);
		publicarNotificacionEntregaFallidaParaAdmin(entrega, motivo, replanificable);

		if(Boolean.TRUE.equals((replanificable))){
			replanificarDonaciones(entrega);
		}

		cerrarRutaSiTermino(entrega);
		return entrega;
	}

	public Entrega confirmarRecepcionDeLaEntidad(UUID idEntrega, UUID idEntidad,
			List<FotoSubida> fotos) {
		validarQueSeaDeLaEntidad(idEntrega, idEntidad);
		if (!entregaRepository.buscarEntregaPorId(idEntrega).estaEnTraslado()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"La entrega no está en traslado, no se puede confirmar");
		}
		return confirmarRecepcion(idEntrega, fotoService.guardarFotosDeRecepcion(fotos));
	}

	public Entrega marcarNoSatisfactoriaDeLaEntidad(UUID idEntrega, UUID idEntidad, String motivo,
			Boolean replanificable) {
		validarQueSeaDeLaEntidad(idEntrega, idEntidad);
		return marcarEntregaNoSatisfactoria(idEntrega, motivo, replanificable);
	}

	public Entrega marcarNoSatisfactoriaDelCamion(UUID idEntrega, UUID idCamion, String motivo) {
		validarQueSeaDelCamion(idEntrega, idCamion);
		return marcarEntregaNoSatisfactoria(idEntrega, motivo, true);
	}

	private void cerrarRutaSiTermino(Entrega entrega) {
		if (entrega.getIdRuta() == null || !rutaRepository.existeRutaConId(entrega.getIdRuta())) {
			return;
		}
		Ruta ruta = rutaRepository.buscarRutaPorId(entrega.getIdRuta());
		List<Entrega> entregas = entregaRepository.buscarPorIdRuta(entrega.getIdRuta());
		if(ruta.finalizarSiTermino(entregas)){
			rutaRepository.modificarRuta(ruta);
		}
	}

	private void validarQueSeaDeLaEntidad(UUID idEntrega, UUID idEntidad) {
		boolean esDeLaEntidad = idEntidad != null
				&& idEntrega != null
				&& entregaRepository.existeEntregaConId(idEntrega)
				&& idEntidad.equals(entregaRepository.buscarEntregaPorId(idEntrega).getIdEntidadBeneficiaria());
		if (!esDeLaEntidad) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La entrega no es de tu entidad");
		}
	}

	private void validarQueSeaDelCamion(UUID idEntrega, UUID idCamion) {
		boolean esDelCamion = idCamion != null
				&& idEntrega != null
				&& entregaRepository.existeEntregaConId(idEntrega)
				&& idCamion.equals(entregaRepository.buscarEntregaPorId(idEntrega).getIdCamion());
		if (!esDelCamion) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La entrega no es de tu camión");
		}
	}

	private void marcarDonacionesComoEntregadas(Entrega entrega) {
		for (UUID idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
					idDonacionResultante,
					"ENTREGADA",
					"Entrega confirmada por la entidad beneficiaria"
			));
		}
	}

	private void marcarDonacionesComoEntregaFallida(Entrega entrega, String motivo) {
		for (UUID idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
					idDonacionResultante,
					"ENTREGA_FALLIDA",
					motivo
			));
		}
	}

	private void publicarNotificacionEntregaExitosaParaEntidad(Entrega entrega) {
		EventoNotificacionDTO evento = new EventoNotificacionDTO(
				"entrega.exitosa.entidad",
				entidadDestinatarioDe(entrega)
		);

		cargarDatosEntregaExitosa(evento, entrega, entidadRazonSocialDe(entrega));
		publicadorEventos.publicarEventoDeLogistica("entrega.exitosa", evento);
	}

	private void publicarNotificacionesEntregaExitosaParaDonantes(Entrega entrega) {
		String entidadRazonSocial = entidadRazonSocialDe(entrega);
		Set<UUID> idsDonantesNotificados = new HashSet<>();

		for (UUID idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			DonacionAsignadaLogistica datos = datosDe(idDonacionResultante);

			if (idsDonantesNotificados.contains(datos.getDonanteId())) {
				continue;
			}

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"entrega.exitosa.donante",
					datos.getDonanteDestinatario()
			);

			cargarDatosEntregaExitosa(evento, entrega, entidadRazonSocial);
			publicadorEventos.publicarEventoDeLogistica("entrega.exitosa", evento);

			idsDonantesNotificados.add(datos.getDonanteId());
		}
	}

	private void publicarNotificacionEntregaFallidaParaEntidad(
			Entrega entrega,
			String motivo,
			Boolean replanificable
	) {
		EventoNotificacionDTO evento = new EventoNotificacionDTO(
				"entrega.fallida.entidad",
				entidadDestinatarioDe(entrega)
		);

		cargarDatosEntregaFallida(evento, entrega, entidadRazonSocialDe(entrega), motivo, replanificable);
		publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);
	}

	private void publicarNotificacionesEntregaFallidaParaDonantes(
			Entrega entrega,
			String motivo,
			Boolean replanificable
	) {
		String entidadRazonSocial = entidadRazonSocialDe(entrega);
		Set<UUID> idsDonantesNotificados = new HashSet<>();

		for (UUID idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			DonacionAsignadaLogistica datos = datosDe(idDonacionResultante);

			if (idsDonantesNotificados.contains(datos.getDonanteId())) {
				continue;
			}

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"entrega.fallida.donante",
					datos.getDonanteDestinatario()
			);

			cargarDatosEntregaFallida(evento, entrega, entidadRazonSocial, motivo, replanificable);
			publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);

			idsDonantesNotificados.add(datos.getDonanteId());
		}
	}

	private void publicarNotificacionEntregaFallidaParaAdmin(
			Entrega entrega,
			String motivo,
			Boolean replanificable
	) {
		EventoNotificacionDTO evento = new EventoNotificacionDTO(
				"entrega.fallida.admin",
				destinatarioAdmin()
		);

		cargarDatosEntregaFallida(evento, entrega, entidadRazonSocialDe(entrega), motivo, replanificable);
		publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);
	}

	private void cargarDatosEntregaExitosa(
			EventoNotificacionDTO evento,
			Entrega entrega,
			String entidadRazonSocial
	) {
		LocalDateTime fechaHora = LocalDateTime.now();

		evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
		evento.agregarDato("entidad", entidadRazonSocial);
		evento.agregarDato("fecha", fechaHora.toLocalDate().toString());
		evento.agregarDato("hora", fechaHora.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
		evento.agregarDato("nroPatente", obtenerPatenteCamion(entrega.getIdCamion()));
		evento.agregarDato("comprobante", generarComprobante(entrega, fechaHora));
		evento.agregarDato("estado", entrega.getEstadoEntrega().name());
	}

	private void cargarDatosEntregaFallida(
			EventoNotificacionDTO evento,
			Entrega entrega,
			String entidadRazonSocial,
			String motivo,
			Boolean replanificable
	) {
		evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
		evento.agregarDato("entidad", entidadRazonSocial);
		evento.agregarDato("motivo", motivo);
		evento.agregarDato("nroPatente", obtenerPatenteCamion(entrega.getIdCamion()));
		evento.agregarDato("estado", estadoReplanificacion(entrega, replanificable));
	}

	private String estadoReplanificacion(Entrega entrega, Boolean replanificable) {
		if (Boolean.TRUE.equals(replanificable)) {
			return entrega.getEstadoEntrega().name() + " - Replanificable";
		}

		return entrega.getEstadoEntrega().name() + " - Requiere revisión";
	}

	private String generarComprobante(Entrega entrega, LocalDateTime fechaHora) {
		return "COMP-ENTREGA-"
				+ entrega.getIdEntrega()
				+ "-"
				+ fechaHora.format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
	}

	private DonacionAsignadaLogistica datosDe(UUID idDonacionResultante) {
		return donacionesAsignadas.buscarPorId(idDonacionResultante)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"No hay datos de la donación resultante " + idDonacionResultante
								+ " en el read-model de logística"
				));
	}

	private DestinatarioNotificacionDTO entidadDestinatarioDe(Entrega entrega) {
		return datosDe(primerIdDonacionResultante(entrega)).getEntidadDestinatario();
	}

	private String entidadRazonSocialDe(Entrega entrega) {
		return datosDe(primerIdDonacionResultante(entrega)).getEntidadRazonSocial();
	}

	private UUID primerIdDonacionResultante(Entrega entrega) {
		if (entrega.getIdsDonacionesResultantes() == null || entrega.getIdsDonacionesResultantes().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La entrega no tiene donaciones resultantes asociadas"
			);
		}
		return entrega.getIdsDonacionesResultantes().get(0);
	}

	private Optional<EntregaRecibidaResponse> entregaRecibida(
			Entrega entrega,
			Map<UUID, DonacionAsignadaLogistica> donaciones
	) {
		List<DonacionAsignadaLogistica> datos = idsDonacionesDe(entrega).stream()
				.map(donaciones::get)
				.filter(Objects::nonNull)
				.toList();

		if (datos.isEmpty()) {
			return Optional.empty();
		}

		DonacionAsignadaLogistica primera = datos.get(0);
		if (primera.getLatitudEntidad() == null || primera.getLongitudEntidad() == null) {
			return Optional.empty();
		}

		EntregaRecibidaResponse.Entidad entidad = new EntregaRecibidaResponse.Entidad(
				entrega.getIdEntidadBeneficiaria(),
				primera.getEntidadRazonSocial(),
				primera.getDireccionEntidad(),
				primera.getLatitudEntidad(),
				primera.getLongitudEntidad()
		);
		List<EntregaRecibidaResponse.Bien> bienes = datos.stream()
				.map(donacion -> new EntregaRecibidaResponse.Bien(
						donacion.getDescripcionBien(),
						donacion.getCantidad(),
						donacion.getPesoTotalKg()
				))
				.toList();

		return Optional.of(new EntregaRecibidaResponse(
				entrega.getIdEntrega(),
				fechaRecepcion(entrega),
				entidad,
				bienes,
				entrega.getFotos() != null ? entrega.getFotos() : List.of(),
				List.copyOf(idsDonacionesDe(entrega))
		));
	}

	private EntregaActivaResponse entregaActiva(
			Entrega entrega,
			Map<UUID, DonacionAsignadaLogistica> donaciones,
			Map<UUID, PosicionCamion> ultimasPosiciones
	) {
		List<DonacionAsignadaLogistica> datos = idsDonacionesDe(entrega).stream()
				.map(donaciones::get)
				.filter(Objects::nonNull)
				.toList();
		DonacionAsignadaLogistica primera = datos.isEmpty() ? null : datos.get(0);

		EntregaActivaResponse.Destino destino = new EntregaActivaResponse.Destino(
				entrega.getIdEntidadBeneficiaria(),
				primera != null ? primera.getEntidadRazonSocial() : null,
				primera != null ? primera.getDireccionEntidad() : entrega.getDireccionEntrega(),
				primera != null ? primera.getLatitudEntidad() : null,
				primera != null ? primera.getLongitudEntidad() : null
		);
		List<EntregaActivaResponse.Bien> bienes = datos.stream()
				.map(donacion -> new EntregaActivaResponse.Bien(
						donacion.getDescripcionBien(),
						donacion.getCantidad()
				))
				.toList();
		PosicionCamion ultima = ultimasPosiciones.get(entrega.getIdRuta());
		EntregaActivaResponse.Posicion posicion = ultima != null
				? new EntregaActivaResponse.Posicion(
						ultima.getLatitud(),
						ultima.getLongitud(),
						ultima.getTimestamp()
				)
				: null;

		return new EntregaActivaResponse(
				entrega.getIdEntrega(),
				entrega.getOrden(),
				bienes,
				destino,
				new EntregaActivaResponse.Camion(entrega.getIdCamion(), patenteDe(entrega.getIdCamion())),
				posicion,
				deposito
		);
	}

	private String patenteDe(UUID idCamion) {
		if (idCamion == null) {
			return null;
		}
		try {
			return camionRepository.buscarCamionPorId(idCamion).getPatente();
		} catch (ResponseStatusException e) {
			return null;
		}
	}

	private LocalDateTime fechaRecepcion(Entrega entrega) {
		if (entrega.getHistorial() == null) {
			return null;
		}

		return entrega.getHistorial().stream()
				.filter(cambio -> cambio.getEstado() == EstadoEntrega.RECIBIDA)
				.map(HistorialEstadoEntrega::getFechaHora)
				.filter(Objects::nonNull)
				.max(Comparator.naturalOrder())
				.orElse(null);
	}

	private List<UUID> idsDonacionesDe(Entrega entrega) {
		return entrega.getIdsDonacionesResultantes() != null
				? entrega.getIdsDonacionesResultantes()
				: List.of();
	}

	private DestinatarioNotificacionDTO destinatarioAdmin() {
		UUID adminId = UUID.nameUUIDFromBytes(
				("admin:" + adminEmail).getBytes(StandardCharsets.UTF_8)
		);

		return new DestinatarioNotificacionDTO(
				adminId,
				adminNombre,
				adminEmail,
				null,
				null,
				"EMAIL"
		);
	}

	private String obtenerPatenteCamion(UUID idCamion) {
		try {
			Camion camion = camionRepository.buscarCamionPorId(idCamion);
			return camion.getPatente();
		} catch (ResponseStatusException exception) {
			return "Camión ID " + idCamion;
		}
	}

	public Entrega construirEntregaDesdeRequest(EntregaRequest request, UUID idEntrega) {
		return new Entrega(idEntrega,request.estadoEntrega(),request.direccionEntrega(),
				request.fechaEntrega(),
				request.justificacion(),
				request.fotos(),
				request.orden(),
				request.idsDonacionesResultantes(),
				request.idCamion(),
				request.idRuta(),
				request.idEntidadBeneficiaria(),
				new ArrayList<>()
		);
	}

	public Entrega cambiarEstado(UUID idEntrega, CambioEstadoEntregaRequest request) {
		if (request.estadoEntrega() == EstadoEntrega.RECIBIDA) {
			if (request.fotos() == null || request.fotos().isEmpty()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"Debe adjuntar al menos una foto de la donación recibida"
				);
			}
			return confirmarRecepcion(idEntrega, request.fotos());
		}

		if (request.estadoEntrega() == EstadoEntrega.NO_RECIBIDA) {
			if (request.justificacion() == null || request.justificacion().isBlank()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"La justificación es obligatoria"
				);
			}
			return marcarEntregaNoSatisfactoria(idEntrega, request.justificacion(), null);
		}

		throw new ResponseStatusException(
				HttpStatus.BAD_REQUEST,
				"Transición de estado no soportada"
		);
	}

	private List<HistorialEstadoEntrega> generarHistorialInicial(EstadoEntrega estadoEntrega) {
		List<HistorialEstadoEntrega> historial = new ArrayList<>();
		historial.add(new HistorialEstadoEntrega(estadoEntrega, LocalDateTime.now()));
		return historial;
	}

	private void validarRequestCreacion(EntregaRequest request) {
		validarRequestModificacion(request);
	}

	private void validarRequestModificacion(EntregaRequest request) {
		if (request.estadoEntrega() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El estado de la entrega es obligatorio"
			);
		}

		if (request.direccionEntrega() == null || request.direccionEntrega().isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La dirección de entrega es obligatoria"
			);
		}

		if (request.fechaEntrega() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La fecha de entrega es obligatoria"
			);
		}

		if (request.orden() == null || request.orden() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El orden de la entrega debe ser mayor a cero"
			);
		}

		if (request.idsDonacionesResultantes() == null || request.idsDonacionesResultantes().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La entrega debe tener al menos una donación resultante asociada"
			);
		}

		if (request.idCamion() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión es obligatorio"
			);
		}

		if (request.idEntidadBeneficiaria() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entidad beneficiaria es obligatorio"
			);
		}
	}

	private void validarId(UUID idEntrega) {
		if (idEntrega == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entrega es obligatorio"
			);
		}
	}
// TODO chequear que marcarEntregaNoSatisfactoria no genere problemas pasando el replanificable como null
	public void replanificarDonaciones(Entrega entrega){
		for (UUID idDonacionResultante : entrega.getIdsDonacionesResultantes()){
			DonacionAsignadaLogistica donacion = datosDe(idDonacionResultante);
			donacion.replanificar();
			donacionesAsignadas.guardar(donacion);
		}
	}
}
