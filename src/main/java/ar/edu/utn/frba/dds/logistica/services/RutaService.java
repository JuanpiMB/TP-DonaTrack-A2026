package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.domain.Ruta;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.requests.PosicionRequest;
import ar.edu.utn.frba.dds.logistica.requests.RutaRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RutaService {

	private final RutaRepository rutaRepository;
	private final EntregaRepository entregaRepository;
	private final SimpMessagingTemplate messagingTemplate;

	public RutaService(RutaRepository rutaRepository, EntregaRepository entregaRepository,
						SimpMessagingTemplate messagingTemplate) {
		this.rutaRepository = rutaRepository;
		this.entregaRepository = entregaRepository;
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

		throw new ResponseStatusException(
				HttpStatus.BAD_REQUEST,
				"Transición de estado no soportada"
		);
	}

	private Ruta iniciarRuta(Long idRuta) {
		validarId(idRuta);
		Ruta ruta = rutaRepository.buscarRutaPorId(idRuta);

		if (ruta.getEstadoRuta() != EstadoRuta.PLANIFICADA) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La ruta ya fue iniciada o finalizada"
			);
		}

		ruta.iniciar();

		entregaRepository.obtenerEntregas().stream()
				.filter(entrega -> idRuta.equals(entrega.getIdRuta()))
				.forEach(entrega -> entrega.iniciarTraslado());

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

	private void validarRequestCreacion(RutaRequest request) {
		if (request.idRuta() == null || request.idRuta() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la ruta debe ser mayor a cero"
			);
		}

		validarRequestModificacion(request);
	}

	private void validarRequestModificacion(RutaRequest request) {
		if (request.fecha() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La fecha de la ruta es obligatoria"
			);
		}

		if (request.estadoRuta() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El estado de la ruta es obligatorio"
			);
		}

		if (request.idCamion() == null || request.idCamion() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión debe ser mayor a cero"
			);
		}

		if (request.destinos() == null || request.destinos().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La ruta debe tener al menos un destino"
			);
		}
	}

	private void validarId(Long idRuta) {
		if (idRuta == null || idRuta <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la ruta debe ser mayor a cero"
			);
		}
	}
}