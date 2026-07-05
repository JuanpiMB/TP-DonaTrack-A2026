package ar.edu.utn.frba.dds.logistica.services;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.requests.CamionRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CamionService {
	private final CamionRepository camionRepository;

	public CamionService(CamionRepository camionRepository) {
		this.camionRepository = camionRepository;
	}

	public List<Camion> obtenerCamiones(){
		return camionRepository.obtenerCamiones();
	}

	public Camion obtenerCamion(Long id){
		return camionRepository.buscarCamionPorId(id);
	}

	public Camion crearCamion(CamionRequest request){
		validarRequestCreacion(request);

		if (camionRepository.existeCamionConId(request.idCamion())) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Ya existe un camion con ese id"
			);
		}

		Camion camion =  new Camion(
				request.patente(),
				request.capacidadVolumenM3(),
				request.alturaM(),
				request.capacidadCargaKG(),
				request.activo() != null ? request.activo() : true,
				request.idCamion()
		);
		return camionRepository.guardarCamion(camion);
	}


	public Camion modificarCamion(Long id, CamionRequest request){
		validarId(id);
		validarRequestModificacion(request);

		Camion camion = new Camion(
				request.patente(),
				request.capacidadVolumenM3(),
				request.alturaM(),
				request.capacidadCargaKG(),
				request.activo(),
				id
		);

		return camionRepository.ModificarCamion(camion);
	}

	public Camion eliminarCamion(Long idCamion){
		validarId(idCamion);
		return camionRepository.eliminarCamion(idCamion);
	}

	private void validarRequestCreacion(CamionRequest request) {
		if (request.idCamion() == null || request.idCamion() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión debe ser mayor a cero"
			);
		}

		validarRequestModificacion(request);
	}

	private void validarRequestModificacion(CamionRequest request) {
		if (request.patente() == null || request.patente().isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La patente es obligatoria"
			);
		}

		if (request.capacidadVolumenM3() == null || request.capacidadVolumenM3() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La capacidad de volumen debe ser mayor a cero"
			);
		}

		if (request.alturaM() == null || request.alturaM() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La altura debe ser mayor a cero"
			);
		}

		if (request.capacidadCargaKG() == null || request.capacidadCargaKG() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La capacidad de carga debe ser mayor a cero"
			);
		}
	}

	private void validarId(Long idCamion) {
		if (idCamion == null || idCamion <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión debe ser mayor a cero"
			);
		}
	}

}
