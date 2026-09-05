package ar.edu.utn.frba.dds.logistica.repositories;
import static dev.morphia.query.experimental.filters.Filters.eq;

import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import dev.morphia.Datastore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
@Data
public class CamionRepository {

	private final Datastore datastore;

	public CamionRepository(Datastore datastore) {
		this.datastore = datastore;
	}

	public List<Camion> obtenerCamiones(){
		return datastore.find(Camion.class).iterator().toList();
	}

	public Camion buscarCamionPorId(UUID idCamion) {
		Camion camion = datastore.find(Camion.class)
				.filter(eq("idCamion", idCamion))
				.first();

		if (camion == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El camion no fue encontrado");
		}

		return camion;
	}


	public Camion guardarCamion(Camion camion) {
		if (camion.getIdCamion() == null) {
			camion.setIdCamion(UUID.randomUUID());
		}
		return datastore.save(camion);
	}


	public Camion modificarCamion(Camion camion) {
		buscarCamionPorId(camion.getIdCamion());
		return datastore.save(camion);
	}

	public Camion eliminarCamion (UUID idCamion){
		Camion camionAEliminar = buscarCamionPorId(idCamion);
		datastore.delete(camionAEliminar);
		return camionAEliminar;
	}

	public boolean existeCamionConId(UUID idCamion) {
		return datastore.find(Camion.class).filter(eq("idCamion", idCamion)).count() > 0;
	}
}