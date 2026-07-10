package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.domain.Ruta;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.requests.PosicionRequest;
import ar.edu.utn.frba.dds.logistica.requests.RutaRequest;
import ar.edu.utn.frba.dds.notificaciones.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.PublicadorEventosDeNotificacion;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RutaService {

	private final RutaRepository rutaRepository;
	private final EntregaRepository entregaRepository;
	private final SimpMessagingTemplate messagingTemplate;
	private final CamionRepository camionRepository;
	private final EntidadBeneficiariaRepository entidadRepository;
	private final DonacionRepository donacionRepository;
	private final DonanteRepository donanteRepository;
	private final PublicadorEventosDeNotificacion publicadorEventos;

	public RutaService(
			RutaRepository rutaRepository,
			EntregaRepository entregaRepository,
			CamionRepository camionRepository,
			EntidadBeneficiariaRepository entidadRepository,
			DonacionRepository donacionRepository,
			DonanteRepository donanteRepository,
			PublicadorEventosDeNotificacion publicadorEventos,
			SimpMessagingTemplate messagingTemplate
	) {
		this.rutaRepository = rutaRepository;
		this.entregaRepository = entregaRepository;
		this.camionRepository = camionRepository;
		this.entidadRepository = entidadRepository;
		this.donacionRepository = donacionRepository;
		this.donanteRepository = donanteRepository;
		this.publicadorEventos = publicadorEventos;
		this.messagingTemplate = messagingTemplate;
	}

	public List<Ruta> obtenerRutas() {
		return rutaRepository.obtenerRutas();
	}

	public Ruta obtenerRuta(Long idRuta) {
		validarId(idRuta);
		return rutaRepository.buscarRutaPorId(idRuta);
	}

	public Ruta crearRuta(RutaRequest request) {
		validarRequestCreacion(request);

		if (rutaRepository.existeRutaConId(request.idRuta())) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Ya existe una ruta con ese id"
			);
		}

		Ruta ruta = new Ruta(
				request.idRuta(),
				request.fecha(),
				request.estadoRuta(),
				request.posicionCamion(),
				request.destinos(),
				request.idCamion()
		);

		return rutaRepository.guardarRuta(ruta);
	}

	public Ruta modificarRuta(Long idRuta, RutaRequest request) {
		validarId(idRuta);
		validarRequestModificacion(request);

		Ruta ruta = new Ruta(
				idRuta,
				request.fecha(),
				request.estadoRuta(),
				request.posicionCamion(),
				request.destinos(),
				request.idCamion()
		);

		return rutaRepository.modificarRuta(ruta);
	}

	public Ruta eliminarRuta(Long idRuta) {
		validarId(idRuta);
		return rutaRepository.eliminarRuta(idRuta);
	}

	public Ruta cambiarEstado(Long idRuta, CambioEstadoRutaRequest request) {
		if (request.estadoRuta() == EstadoRuta.EN_CURSO) {
			return iniciarRuta(idRuta);
		}
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transición de estado no soportada");
	}

	public Ruta iniciarRuta(Long idRuta) {
		validarId(idRuta);
		Ruta ruta = rutaRepository.buscarRutaPorId(idRuta);

		if (ruta.getEstadoRuta() != EstadoRuta.PLANIFICADA) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La ruta ya fue iniciada o finalizada"
			);
		}
		ruta.iniciar();
		rutaRepository.modificarRuta(ruta);

		for (Entrega entrega : entregaRepository.obtenerEntregas().stream()
				.filter(e -> idRuta.equals(e.getIdRuta())).toList()) {
			entrega.iniciarTraslado();
			publicarNotificacionInicioRutaParaEntidad(ruta, entrega);
			publicarNotificacionesInicioRutaParaDonantes(ruta, entrega);
		}

		return ruta;
	}

	public Ruta actualizarPosicion(Long idRuta, PosicionRequest request) {
		validarId(idRuta);
		Ruta ruta = rutaRepository.buscarRutaPorId(idRuta);

		if (ruta.getEstadoRuta() != EstadoRuta.EN_CURSO) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Solo se puede actualizar la posición de una ruta en curso"
			);
		}

		ruta.actualizarPosicion(request.latitud(), request.longitud(), request.velocidadKmh(), request.timestamp());
		messagingTemplate.convertAndSend("/topic/rutas/" + idRuta + "/posicion", ruta.getPosicionCamion());
		return ruta;
	}

		private List<Entrega> obtenerEntregasPendientesDeLaRuta (Ruta ruta){
			return entregaRepository.obtenerEntregas()
					.stream()
					.filter(entrega -> ruta.getIdCamion().equals(entrega.getIdCamion()))
					.filter(entrega -> ruta.getDestinos() != null
							&& ruta.getDestinos().contains(entrega.getDireccionEntrega()))
					.filter(entrega -> EstadoEntrega.PENDIENTE.equals(entrega.getEstadoEntrega()))
					.toList();
		}

		private void publicarNotificacionInicioRutaParaEntidad (Ruta ruta, Entrega entrega){
			EntidadBeneficiaria entidad = entidadRepository.buscarEntidadPorId(
					entrega.getIdEntidadBeneficiaria()
			);

			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"ruta.iniciada.entidad",
					destinatarioDeEntidad(entidad)
			);

			evento.agregarDato("idRuta", String.valueOf(ruta.getIdRuta()));
			evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
			evento.agregarDato("nroPatente", obtenerPatenteCamion(ruta.getIdCamion()));
			evento.agregarDato("mapaUrl", generarMapaUrl(ruta.getIdRuta()));

			publicadorEventos.publicarEventoDeLogistica("ruta.iniciada", evento);
		}

		private void publicarNotificacionesInicioRutaParaDonantes (Ruta ruta, Entrega entrega){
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
						"ruta.iniciada.donante",
						destinatarioDeDonante(donante)
				);

				evento.agregarDato("idRuta", String.valueOf(ruta.getIdRuta()));
				evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
				evento.agregarDato("nroPatente", obtenerPatenteCamion(ruta.getIdCamion()));
				evento.agregarDato("mapaUrl", generarMapaUrl(ruta.getIdRuta()));

				publicadorEventos.publicarEventoDeLogistica("ruta.iniciada", evento);
				idsDonantesNotificados.add(donacion.getIdDonanteAsociado());
			}
		}

		private Donacion buscarDonacionPorIdDonacionResultante (Long idDonacionResultante){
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

		private DestinatarioNotificacionDTO destinatarioDeDonante (Donante donante){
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

		private DestinatarioNotificacionDTO destinatarioDeEntidad (EntidadBeneficiaria entidad){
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

		private String contactoPorTipo (PerfilDeContacto perfil, TipoContacto tipo){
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

		private String nombreDonante (Donante donante){
			if (donante.getNombre() != null && !donante.getNombre().isBlank()) {
				return donante.getNombre();
			}

			if (donante.getRazonSocial() != null && !donante.getRazonSocial().isBlank()) {
				return donante.getRazonSocial();
			}

			return "Donante";
		}

	public String obtenerPatenteCamion (Long idCamion){
		try {
			Camion camion = camionRepository.buscarCamionPorId(idCamion);
			return camion.getPatente();
		} catch (ResponseStatusException exception) {
			return "Camión ID " + idCamion;
		}
	}

	public void validarId (Long idRuta){
		if (idRuta == null || idRuta <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la ruta debe ser mayor a cero"
			);
		}
	}
	public void validarRequestModificacion (RutaRequest request){
		if (request.fecha() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La fecha de la ruta es obligatoria"
			);
		}
		if (request.estadoRuta() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado de la ruta es obligatorio");
		}

		if (request.idCamion() == null || request.idCamion() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del camión debe ser mayor a cero");
		}

		if (request.destinos() == null || request.destinos().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ruta debe tener al menos un destino");
		}
	}
	public void validarRequestCreacion (RutaRequest request){
		if (request.idRuta() == null || request.idRuta() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la ruta debe ser mayor a cero"
			);
		}
		validarRequestModificacion(request);
	}

	public String generarMapaUrl (Long idRuta){
		return "http://localhost:8080/rutas/" + idRuta + "/mapa";
	}
}
