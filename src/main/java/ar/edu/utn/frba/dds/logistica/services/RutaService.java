package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.domain.Ruta;
import ar.edu.utn.frba.dds.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.requests.RutaRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RutaService {

	private final RutaRepository rutaRepository;

	public RutaService(RutaRepository rutaRepository) {
		this.rutaRepository = rutaRepository;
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