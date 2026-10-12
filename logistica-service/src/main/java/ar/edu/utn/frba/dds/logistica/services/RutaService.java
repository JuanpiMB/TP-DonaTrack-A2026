package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.logistica.pubs.PublicadorCambioEstadoDonacion;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.logistica.domain.donacion.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.ruta.Ruta;
import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import ar.edu.utn.frba.dds.logistica.repositories.PosicionCamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionAsignadaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.requests.PosicionRequest;
import ar.edu.utn.frba.dds.logistica.requests.RutaRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RutaService {

	private final RutaRepository rutaRepository;
	private final EntregaRepository entregaRepository;
	private final SimpMessagingTemplate messagingTemplate;
	private final PosicionCamionRepository posicionCamionRepository;
	private final CamionRepository camionRepository;
	private final DonacionAsignadaRepository donacionesAsignadas;
	private final PublicadorEventosDeNotificacion publicadorEventos;
	private final PublicadorCambioEstadoDonacion publicadorCambioEstado;
	private final String baseUrl;

	public RutaService(
			RutaRepository rutaRepository,
			EntregaRepository entregaRepository,
			CamionRepository camionRepository,
			PosicionCamionRepository posicionCamionRepository,
			DonacionAsignadaRepository donacionesAsignadas,
			PublicadorEventosDeNotificacion publicadorEventos,
			PublicadorCambioEstadoDonacion publicadorCambioEstado,
			SimpMessagingTemplate messagingTemplate,
			@Value("${logistica.base-url}") String baseUrl
	) {
		this.rutaRepository = rutaRepository;
		this.entregaRepository = entregaRepository;
		this.camionRepository = camionRepository;
		this.posicionCamionRepository = posicionCamionRepository;
		this.donacionesAsignadas = donacionesAsignadas;
		this.publicadorEventos = publicadorEventos;
		this.messagingTemplate = messagingTemplate;
		this.publicadorCambioEstado = publicadorCambioEstado;
		this.baseUrl = baseUrl;
	}

	public List<Ruta> obtenerRutas() {
		List<Ruta> rutas = rutaRepository.obtenerRutas();
		rutas.forEach(this::completarUltimaPosicion);
		return rutas;
	}

	public Ruta obtenerRuta(UUID idRuta) {
		validarId(idRuta);
		return completarUltimaPosicion(rutaRepository.buscarRutaPorId(idRuta));
	}

	public Ruta crearRuta(RutaRequest request) {
		validarRequestCreacion(request);

		Ruta ruta = new Ruta(
				null,
				request.fecha(),
				request.estadoRuta(),
				request.posicionCamion(),
				request.destinos(),
				request.idCamion()
		);

		return rutaRepository.guardarRuta(ruta);
	}

	public Ruta modificarRuta(UUID idRuta, RutaRequest request) {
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

	public Ruta eliminarRuta(UUID idRuta) {
		validarId(idRuta);
		return rutaRepository.eliminarRuta(idRuta);
	}

	public Ruta cambiarEstado(UUID idRuta, CambioEstadoRutaRequest request) {
		if (request.estadoRuta() == EstadoRuta.EN_CURSO) {
			return iniciarRuta(idRuta);
		}
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transición de estado no soportada");
	}

	public Ruta iniciarRuta(UUID idRuta) {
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

		for (Entrega entrega : entregaRepository.buscarPorIdRuta(idRuta)) {
			entrega.iniciarTraslado();
			entregaRepository.modificarEntrega(entrega);
			for(UUID idDonacion : entrega.getIdsDonacionesResultantes()){
				publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
						idDonacion,
						"EN_TRASLADO",
						"El chofer inicio el recorrido"
				));
			}
			publicarNotificacionInicioRutaParaEntidad(ruta, entrega);
			publicarNotificacionesInicioRutaParaDonantes(ruta, entrega);
		}

		return ruta;
	}

	public Ruta actualizarPosicion(UUID idRuta, PosicionRequest request) {
		validarId(idRuta);
		Ruta ruta = rutaRepository.buscarRutaPorId(idRuta);

		if (ruta.getEstadoRuta() != EstadoRuta.EN_CURSO) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Solo se puede actualizar la posición de una ruta en curso"
			);
		}

		PosicionCamion posicion = ruta.actualizarPosicion(request.latitud(), request.longitud(), request.velocidadKmh(), request.timestamp());
		posicionCamionRepository.guardar(posicion);
		messagingTemplate.convertAndSend("/topic/rutas/" + idRuta + "/posicion", posicion);

		return ruta;
	}

	public Ruta iniciarRutaDelCamion(UUID idRuta, UUID idCamion) {
		validarQueSeaDelCamion(idRuta, idCamion);
		return iniciarRuta(idRuta);
	}

	public Ruta actualizarPosicionDelCamion(UUID idRuta, UUID idCamion, PosicionRequest request) {
		validarQueSeaDelCamion(idRuta, idCamion);
		return actualizarPosicion(idRuta, request);
	}

	private void validarQueSeaDelCamion(UUID idRuta, UUID idCamion) {
		boolean esDelCamion = idCamion != null
				&& rutaRepository.existeRutaConId(idRuta)
				&& idCamion.equals(rutaRepository.buscarRutaPorId(idRuta).getIdCamion());
		if (!esDelCamion) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La ruta no es de tu camión");
		}
	}

	private Ruta completarUltimaPosicion(Ruta ruta) {
		ruta.setPosicionCamion(posicionCamionRepository.ultimaPosicion(ruta.getIdRuta()));
		return ruta;
	}

	public List<PosicionCamion> obtenerRecorrido(UUID idRuta) {
		validarId(idRuta);
		rutaRepository.buscarRutaPorId(idRuta);
		return posicionCamionRepository.buscarPorIdRuta(idRuta);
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
			EventoNotificacionDTO evento = new EventoNotificacionDTO(
					"ruta.iniciada.entidad",
					entidadDestinatarioDe(entrega)
			);

			evento.agregarDato("idRuta", String.valueOf(ruta.getIdRuta()));
			evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
			evento.agregarDato("nroPatente", obtenerPatenteCamion(ruta.getIdCamion()));
			evento.agregarDato("mapaUrl", generarMapaUrl(ruta.getIdRuta()));

			publicadorEventos.publicarEventoDeLogistica("ruta.iniciada", evento);
		}

		private void publicarNotificacionesInicioRutaParaDonantes (Ruta ruta, Entrega entrega){
			Set<UUID> idsDonantesNotificados = new HashSet<>();

			for (UUID idDonacionResultante : entrega.getIdsDonacionesResultantes()) {
				DonacionAsignadaLogistica datos = datosDe(idDonacionResultante);

				if (idsDonantesNotificados.contains(datos.getDonanteId())) {
					continue;
				}

				EventoNotificacionDTO evento = new EventoNotificacionDTO(
						"ruta.iniciada.donante",
						datos.getDonanteDestinatario()
				);

				evento.agregarDato("idRuta", String.valueOf(ruta.getIdRuta()));
				evento.agregarDato("entregaId", String.valueOf(entrega.getIdEntrega()));
				evento.agregarDato("nroPatente", obtenerPatenteCamion(ruta.getIdCamion()));
				evento.agregarDato("mapaUrl", generarMapaUrl(ruta.getIdRuta()));

				publicadorEventos.publicarEventoDeLogistica("ruta.iniciada", evento);
				idsDonantesNotificados.add(datos.getDonanteId());
			}
		}

		private DonacionAsignadaLogistica datosDe (UUID idDonacionResultante){
			return donacionesAsignadas.buscarPorId(idDonacionResultante)
					.orElseThrow(() -> new ResponseStatusException(
							HttpStatus.NOT_FOUND,
							"No hay datos de la donación resultante " + idDonacionResultante
									+ " en el read-model de logística"
					));
		}

		private DestinatarioNotificacionDTO entidadDestinatarioDe (Entrega entrega){
			if (entrega.getIdsDonacionesResultantes() == null || entrega.getIdsDonacionesResultantes().isEmpty()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"La entrega no tiene donaciones resultantes asociadas"
				);
			}
			return datosDe(entrega.getIdsDonacionesResultantes().get(0)).getEntidadDestinatario();
		}

	public String obtenerPatenteCamion (UUID idCamion){
		try {
			Camion camion = camionRepository.buscarCamionPorId(idCamion);
			return camion.getPatente();
		} catch (ResponseStatusException exception) {
			return "Camión ID " + idCamion;
		}
	}

	public void validarId (UUID idRuta){
		if (idRuta == null) {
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

		if (request.idCamion() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del camión debe ser mayor a cero");
		}

		if (request.destinos() == null || request.destinos().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ruta debe tener al menos un destino");
		}
	}
	public void validarRequestCreacion (RutaRequest request){
		validarRequestModificacion(request);
	}

	public String generarMapaUrl (UUID idRuta){
		return baseUrl + "/rutas/" + idRuta + "/mapa";
	}
}
