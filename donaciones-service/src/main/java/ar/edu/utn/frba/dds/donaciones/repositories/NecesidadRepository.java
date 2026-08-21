package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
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
public class NecesidadRepository {
	@NonNull List<Necesidad> necesidades = new ArrayList<>();

	public List<Necesidad> obtenerNecesidadesPorEntidad(UUID idEntidad){
		return necesidades.stream()
				.filter(n -> idEntidad.equals(n.getEntidad().getId_entidad_beneficiaria()))
				.toList();
	}

	public Necesidad buscarNecesidadPorId(UUID id){
		return necesidades.stream()
				.filter(n -> id.equals(n.getId_necesidad()))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La necesidad no fue encontrada"));
	}

	public  Necesidad guardarNecesidad(Necesidad necesidad){
		necesidades.add(necesidad);
		return necesidad;
	}

	public Necesidad modificarNecesidad(Necesidad necesidad){
		Necesidad necesidadAModificar = buscarNecesidadPorId(necesidad.getId_necesidad());
		necesidades.remove(necesidadAModificar);

		necesidades.add(necesidad);
		return necesidad;
	}

	public void eliminarNecesidad(UUID id){
		Necesidad necesidad = buscarNecesidadPorId(id);
		necesidades.remove(necesidad);
	}
}
