package ar.edu.utn.frba.dds.logistica.services;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.requests.CamionRequest;
import java.util.List;
import java.util.UUID;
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

	public Camion obtenerCamion(UUID id){
		return camionRepository.buscarCamionPorId(id);
	}

	public Camion crearCamion(CamionRequest request){
		validarRequestCreacion(request);

		Camion camion =  new Camion(
				request.patente(),
				request.capacidadVolumenM3(),
				request.alturaM(),
				request.capacidadCargaKG(),
				request.activo() != null ? request.activo() : true,
				null
		);
		return camionRepository.guardarCamion(camion);
	}


	public Camion modificarCamion(UUID id, CamionRequest request){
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

		return camionRepository.modificarCamion(camion);
	}

	public Camion eliminarCamion(UUID idCamion){
		validarId(idCamion);
		return camionRepository.eliminarCamion(idCamion);
	}

	// El id lo genera CamionRepository.guardarCamion() con UUID.randomUUID(), asi que ya no
	// se valida ni se toma del request.
	private void validarRequestCreacion(CamionRequest request) {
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

	private void validarId(UUID idCamion) {
		if (idCamion == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión es obligatorio"
			);
		}
	}

}
