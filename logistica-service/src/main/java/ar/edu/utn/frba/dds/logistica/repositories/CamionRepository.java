package ar.edu.utn.frba.dds.logistica.repositories;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
@Data
public class CamionRepository {
	@NonNull List<Camion> camiones =  new ArrayList<>();

	public List<Camion> obtenerCamiones(){
		return camiones;
	}

	public Camion buscarCamionPorId(Long idCamion){
		return camiones.stream()
				.filter(camion -> camion.getIdCamion().equals(idCamion))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El camion no fue encontrado"));
	}

	public Camion guardarCamion (Camion camion){
		camiones.add(camion);
		return camion;
	}

	public Camion modificarCamion (Camion camion){
		Camion camionAModificar = buscarCamionPorId(camion.getIdCamion());
		camiones.remove(camionAModificar);
		camiones.add(camion);
		return camion;
	}

	public Camion eliminarCamion (Long idCamion){
		Camion camionAEliminar = buscarCamionPorId(idCamion);
		camiones.remove(camionAEliminar);
		return camionAEliminar;
	}

	public boolean existeCamionConId(Long idCamion) {
		return camiones.stream().anyMatch(camion -> camion.getIdCamion().equals(idCamion));
	}
}