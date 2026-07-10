package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.entrega.HistorialEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.requests.EntregaRequest;
import ar.edu.utn.frba.dds.notificaciones.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.PublicadorEventosDeNotificacion;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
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
	private final EntidadBeneficiariaRepository entidadRepository;
	private final DonacionRepository donacionRepository;
	private final DonanteRepository donanteRepository;
	private final PublicadorEventosDeNotificacion publicadorEventos;
	private final String adminEmail;
	private final String adminNombre;

	public EntregaService(
			EntregaRepository entregaRepository,
			CamionRepository camionRepository,
			EntidadBeneficiariaRepository entidadRepository,
			DonacionRepository donacionRepository,
			DonanteRepository donanteRepository,
			PublicadorEventosDeNotificacion publicadorEventos,
			@Value("${donatrack.admin.email:fernandocab912@gmail.com}") String adminEmail,
			@Value("${donatrack.admin.nombre:Administración DonaTrack}") String adminNombre
	) {
		this.entregaRepository = entregaRepository;
		this.camionRepository = camionRepository;
		this.entidadRepository = entidadRepository;
		this.donacionRepository = donacionRepository;
		this.donanteRepository = donanteRepository;
		this.publicadorEventos = publicadorEventos;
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
			DonacionResultante donacionResultante = buscarDonacionResultantePorId(idDonacionResultante);
			EstadoDonacion estadoAnterior = donacionResultante.getEstado();

			//llamar al transicionador de estados, consultar si estaria bien esta decision
			donacionResultante.setEstado(EstadoDonacion.ENTREGADA);
			agregarHistorialDonacion(
					donacionResultante,
					estadoAnterior,
					EstadoDonacion.ENTREGADA,
					"Entrega confirmada por la entidad beneficiaria"
			);
		}
	}

	private void marcarDonacionesComoEntregaFallida(Entrega entrega, String motivo) {
		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			DonacionResultante donacionResultante = buscarDonacionResultantePorId(idDonacionResultante);
			EstadoDonacion estadoAnterior = donacionResultante.getEstado();

			//llamar al transicionador de estados, consultar si estaria bien esta decision
			donacionResultante.setEstado(EstadoDonacion.ENTREGA_FALLIDA);
			agregarHistorialDonacion(
					donacionResultante,
					estadoAnterior,
					EstadoDonacion.ENTREGA_FALLIDA,
					motivo
			);
		}
	}

	private void agregarHistorialDonacion(
			DonacionResultante donacionResultante,
			EstadoDonacion estadoAnterior,
			EstadoDonacion estadoNuevo,
			String motivo
	) {
		if (donacionResultante.getHistorialEstados() == null) {
			donacionResultante.setHistorialEstados(new ArrayList<>());
		}

		donacionResultante.agregarEstadoAlHistorial(
				new HistorialEstados(
						estadoAnterior,
						estadoNuevo,
						new Date(),
						motivo
				)
		);
	}

	private void publicarNotificacionEntregaExitosaParaEntidad(Entrega entrega) {
		EntidadBeneficiaria entidad = entidadRepository.buscarEntidadPorId(
				entrega.getIdEntidadBeneficiaria()
		);

		EventoNotificacionDTO evento = new EventoNotificacionDTO(
				"entrega.exitosa.entidad",
				destinatarioDeEntidad(entidad)
		);

		cargarDatosEntregaExitosa(evento, entrega, entidad);
		publicadorEventos.publicarEventoDeLogistica("entrega.exitosa", evento);
	}

	private void publicarNotificacionesEntregaExitosaParaDonantes(Entrega entrega) {
		EntidadBeneficiaria entidad = entidadRepository.buscarEntidadPorId(
				entrega.getIdEntidadBeneficiaria()
		);

		Set<Long> idsDonantesNotificados = new HashSet<>();

		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			Donacion donacion = buscarDonacionPorIdDonacionResultante(idDonacionResultante);

			if (idsDonantesNotificados.contains(donacion.getIdDonanteAsociado())) {
				continue;
			}

			Donante donante = donanteRepository.buscarDonantePorId(
					donacion.getIdDonanteAsociado()
			);

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"entrega.exitosa.donante",
					destinatarioDeDonante(donante)
			);

			cargarDatosEntregaExitosa(evento, entrega, entidad);
			publicadorEventos.publicarEventoDeLogistica("entrega.exitosa", evento);

			idsDonantesNotificados.add(donacion.getIdDonanteAsociado());
		}
	}

	private void publicarNotificacionEntregaFallidaParaEntidad(
			Entrega entrega,
			String motivo,
			Boolean replanificable
	) {
		EntidadBeneficiaria entidad = entidadRepository.buscarEntidadPorId(
				entrega.getIdEntidadBeneficiaria()
		);

		EventoNotificacionDTO evento = new EventoNotificacionDTO(
				"entrega.fallida.entidad",
				destinatarioDeEntidad(entidad)
		);

		cargarDatosEntregaFallida(evento, entrega, entidad, motivo, replanificable);
		publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);
	}

	private void publicarNotificacionesEntregaFallidaParaDonantes(
			Entrega entrega,
			String motivo,
			Boolean replanificable
	) {
		EntidadBeneficiaria entidad = entidadRepository.buscarEntidadPorId(
				entrega.getIdEntidadBeneficiaria()
		);

		Set<Long> idsDonantesNotificados = new HashSet<>();

		for (Long idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
			Donacion donacion = buscarDonacionPorIdDonacionResultante(idDonacionResultante);

			if (idsDonantesNotificados.contains(donacion.getIdDonanteAsociado())) {
				continue;
			}

			Donante donante = donanteRepository.buscarDonantePorId(
					donacion.getIdDonanteAsociado()
			);

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"entrega.fallida.donante",
					destinatarioDeDonante(donante)
			);

			cargarDatosEntregaFallida(evento, entrega, entidad, motivo, replanificable);
			publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);

			idsDonantesNotificados.add(donacion.getIdDonanteAsociado());
		}
	}

	private void publicarNotificacionEntregaFallidaParaAdmin(
			Entrega entrega,
			String motivo,
			Boolean replanificable
	) {
		EntidadBeneficiaria entidad = entidadRepository.buscarEntidadPorId(
				entrega.getIdEntidadBeneficiaria()
		);

		EventoNotificacionDTO evento = new EventoNotificacionDTO(
				"entrega.fallida.admin",
				destinatarioAdmin()
		);

		cargarDatosEntregaFallida(evento, entrega, entidad, motivo, replanificable);
		publicadorEventos.publicarEventoDeLogistica("entrega.no-satisfactoria", evento);
	}

	private void cargarDatosEntregaExitosa(
			EventoNotificacionDTO evento,
			Entrega entrega,
			EntidadBeneficiaria entidad
	) {
		LocalDateTime fechaHora = LocalDateTime.now();

		evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
		evento.agregarDato("entidad", entidad.getRazonSocial());
		evento.agregarDato("fecha", fechaHora.toLocalDate().toString());
		evento.agregarDato("hora", fechaHora.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
		evento.agregarDato("nroPatente", obtenerPatenteCamion(entrega.getIdCamion()));
		evento.agregarDato("comprobante", generarComprobante(entrega, fechaHora));
		evento.agregarDato("estado", entrega.getEstadoEntrega().name());
	}

	private void cargarDatosEntregaFallida(
			EventoNotificacionDTO evento,
			Entrega entrega,
			EntidadBeneficiaria entidad,
			String motivo,
			Boolean replanificable
	) {
		evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
		evento.agregarDato("entidad", entidad.getRazonSocial());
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

	private Donacion buscarDonacionPorIdDonacionResultante(Long idDonacionResultante) {
		return donacionRepository.obtenerDonaciones()
				.stream()
				.filter(donacion -> donacion.getDonacionesResultantes() != null)
				.filter(donacion -> donacion.getDonacionesResultantes()
						.stream()
						.map(DonacionResultante::getIdDonacion)
						.anyMatch(idDonacionResultante::equals))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"No se encontró la donación asociada a la donación resultante "
								+ idDonacionResultante
				));
	}

	private DonacionResultante buscarDonacionResultantePorId(Long idDonacionResultante) {
		return donacionRepository.obtenerDonaciones()
				.stream()
				.filter(donacion -> donacion.getDonacionesResultantes() != null)
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(donacionResultante -> idDonacionResultante.equals(
						donacionResultante.getIdDonacion()
				))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"No se encontró la donación resultante " + idDonacionResultante
				));
	}

	private DestinatarioNotificacionDTO destinatarioDeDonante(Donante donante) {
		PerfilDeContacto perfil = donante.getPerfilDeContacto();
		Contacto contactoPreferido = perfil.getContactoPredeterminado();

		return new DestinatarioNotificacionDTO(
				nombreDonante(donante),
				contactoPorTipo(perfil, TipoContacto.EMAIL),
				contactoPorTipo(perfil, TipoContacto.SMS),
				contactoPorTipo(perfil, TipoContacto.WHATSAPP),
				contactoPreferido != null ? contactoPreferido.getTipo().name() : null
		);
	}

	private DestinatarioNotificacionDTO destinatarioDeEntidad(EntidadBeneficiaria entidad) {
		Representante representante = entidad.getRepresentantes().get(0);
		PerfilDeContacto perfil = representante.getMedioContacto();
		Contacto contactoPreferido = perfil.getContactoPredeterminado();

		return new DestinatarioNotificacionDTO(
				entidad.getRazonSocial(),
				contactoPorTipo(perfil, TipoContacto.EMAIL),
				contactoPorTipo(perfil, TipoContacto.SMS),
				contactoPorTipo(perfil, TipoContacto.WHATSAPP),
				contactoPreferido != null ? contactoPreferido.getTipo().name() : null
		);
	}

	private DestinatarioNotificacionDTO destinatarioAdmin() {
		return new DestinatarioNotificacionDTO(
				adminNombre,
				adminEmail,
				null,
				null,
				TipoContacto.EMAIL.name()
		);
	}

	private String contactoPorTipo(PerfilDeContacto perfil, TipoContacto tipo) {
		if (perfil == null || perfil.getContactos() == null) {
			return null;
		}

		return perfil.getContactos()
				.stream()
				.filter(contacto -> tipo.equals(contacto.getTipo()))
				.map(Contacto::getContacto)
				.findFirst()
				.orElse(null);
	}

	private String nombreDonante(Donante donante) {
		if (donante.getNombre() != null && !donante.getNombre().isBlank()) {
			return donante.getNombre();
		}

		if (donante.getRazonSocial() != null && !donante.getRazonSocial().isBlank()) {
			return donante.getRazonSocial();
		}

		return "Donante";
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