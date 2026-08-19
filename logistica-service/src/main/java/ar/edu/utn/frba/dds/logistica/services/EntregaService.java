package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.logistica.domain.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.entrega.HistorialEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.messaging.PublicadorCambioEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionesAsignadasStore;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.requests.EntregaRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EntregaService {

	private final EntregaRepository entregaRepository;
	private final CamionRepository camionRepository;
	private final DonacionesAsignadasStore donacionesAsignadas;
	private final PublicadorEventosDeNotificacion publicadorEventos;
	private final PublicadorCambioEstadoDonacion publicadorCambioEstado;
	private final String adminEmail;
	private final String adminNombre;

	public EntregaService(
			EntregaRepository entregaRepository,
			CamionRepository camionRepository,
			DonacionesAsignadasStore donacionesAsignadas,
			PublicadorEventosDeNotificacion publicadorEventos,
			PublicadorCambioEstadoDonacion publicadorCambioEstado,
			@Value("${donatrack.admin.email:fernandocab912@gmail.com}") String adminEmail,
			@Value("${donatrack.admin.nombre:Administración DonaTrack}") String adminNombre
	) {
		this.entregaRepository = entregaRepository;
		this.camionRepository = camionRepository;
		this.donacionesAsignadas = donacionesAsignadas;
		this.publicadorEventos = publicadorEventos;
		this.publicadorCambioEstado = publicadorCambioEstado;
		this.adminEmail = adminEmail;
		this.adminNombre = adminNombre;
	}

	public List<Entrega> obtenerEntregas() {
		return entregaRepository.obtenerEntregas();
	}

	public Entrega obtenerEntrega(Long idEntrega) {
		validarId(idEntrega);
		return entregaRepository.buscarEntregaPorId(idEntrega);
	}

	public Entrega crearEntrega(EntregaRequest request) {
		validarRequestCreacion(request);

		if (entregaRepository.existeEntregaConId(request.idEntrega())) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Ya existe una entrega con ese id"
			);
		}

		Entrega entrega = construirEntregaDesdeRequest(request, request.idEntrega());
		entrega.setHistorial(generarHistorialInicial(request.estadoEntrega()));

		return entregaRepository.guardarEntrega(entrega);
	}

	public Entrega modificarEntrega(Long idEntrega, EntregaRequest request) {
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

	public Entrega eliminarEntrega(Long idEntrega) {
		validarId(idEntrega);
		return entregaRepository.eliminarEntrega(idEntrega);
	}

	public Entrega confirmarRecepcion(Long idEntrega, List<String> fotos) {
		validarId(idEntrega);

		Entrega entrega = entregaRepository.buscarEntregaPorId(idEntrega);
		List<String> fotosSeguras = fotos != null ? fotos : new ArrayList<>();

		entrega.confirmarRecepcion(fotosSeguras);
		entregaRepository.modificarEntrega(entrega);

		marcarDonacionesComoEntregadas(entrega);
		publicarNotificacionEntregaExitosaParaEntidad(entrega);
		publicarNotificacionesEntregaExitosaParaDonantes(entrega);

		return entrega;
	}

	public Entrega marcarEntregaNoSatisfactoria(
			Long idEntrega,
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
		entrega.marcarNoRecibida(motivo);
		entregaRepository.modificarEntrega(entrega);

		marcarDonacionesComoEntregaFallida(entrega, motivo);
		publicarNotificacionEntregaFallidaParaEntidad(entrega, motivo, replanificable);
		publicarNotificacionesEntregaFallidaParaDonantes(entrega, motivo, replanificable);
		publicarNotificacionEntregaFallidaParaAdmin(entrega, motivo, replanificable);

		return entrega;
	}

	private void marcarDonacionesComoEntregadas(Entrega entrega) {
		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
					idDonacionResultante,
					"ENTREGADA",
					"Entrega confirmada por la entidad beneficiaria"
			));
		}
	}

	private void marcarDonacionesComoEntregaFallida(Entrega entrega, String motivo) {
		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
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
		Set<Long> idsDonantesNotificados = new HashSet<>();

		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			DonacionAsignadaLogistica datos = datosDe(idDonacionResultante);

			if (idsDonantesNotificados.contains(datos.donanteId())) {
				continue;
			}

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"entrega.exitosa.donante",
					datos.donanteDestinatario()
			);

			cargarDatosEntregaExitosa(evento, entrega, entidadRazonSocial);
			publicadorEventos.publicarEventoDeLogistica("entrega.exitosa", evento);

			idsDonantesNotificados.add(datos.donanteId());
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
		Set<Long> idsDonantesNotificados = new HashSet<>();

		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			DonacionAsignadaLogistica datos = datosDe(idDonacionResultante);

			if (idsDonantesNotificados.contains(datos.donanteId())) {
				continue;
			}

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"entrega.fallida.donante",
					datos.donanteDestinatario()
			);

			cargarDatosEntregaFallida(evento, entrega, entidadRazonSocial, motivo, replanificable);
			publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);

			idsDonantesNotificados.add(datos.donanteId());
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

	private DonacionAsignadaLogistica datosDe(Long idDonacionResultante) {
		return donacionesAsignadas.buscarPorId(idDonacionResultante)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"No hay datos de la donación resultante " + idDonacionResultante
								+ " en el read-model de logística"
				));
	}

	private DestinatarioNotificacionDTO entidadDestinatarioDe(Entrega entrega) {
		return datosDe(primerIdDonacionResultante(entrega)).entidadDestinatario();
	}

	private String entidadRazonSocialDe(Entrega entrega) {
		return datosDe(primerIdDonacionResultante(entrega)).entidadRazonSocial();
	}

	private Long primerIdDonacionResultante(Entrega entrega) {
		if (entrega.getIdsDonacionesResultantes() == null || entrega.getIdsDonacionesResultantes().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La entrega no tiene donaciones resultantes asociadas"
			);
		}
		return entrega.getIdsDonacionesResultantes().get(0);
	}

	private DestinatarioNotificacionDTO destinatarioAdmin() {
		return new DestinatarioNotificacionDTO(
				adminNombre,
				adminEmail,
				null,
				null,
				"EMAIL"
		);
	}

	private String obtenerPatenteCamion(Long idCamion) {
		try {
			Camion camion = camionRepository.buscarCamionPorId(idCamion);
			return camion.getPatente();
		} catch (ResponseStatusException exception) {
			return "Camión ID " + idCamion;
		}
	}

	public Entrega construirEntregaDesdeRequest(EntregaRequest request, Long idEntrega) {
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

	private Entrega marcarNoRecibida(Long idEntrega, String justificacion) {
		validarId(idEntrega);
		Entrega entrega = entregaRepository.buscarEntregaPorId(idEntrega);
		entrega.marcarNoRecibida(justificacion);
		return entrega;
	}

	public Entrega cambiarEstado(Long idEntrega, CambioEstadoEntregaRequest request) {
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
			return marcarNoRecibida(idEntrega, request.justificacion());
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
		if (request.idEntrega() == null || request.idEntrega() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entrega debe ser mayor a cero"
			);
		}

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

		if (request.idCamion() == null || request.idCamion() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión debe ser mayor a cero"
			);
		}

		if (request.idEntidadBeneficiaria() == null || request.idEntidadBeneficiaria() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entidad beneficiaria debe ser mayor a cero"
			);
		}
	}

	private void validarId(Long idEntrega) {
		if (idEntrega == null || idEntrega <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entrega debe ser mayor a cero"
			);
		}
	}
}
