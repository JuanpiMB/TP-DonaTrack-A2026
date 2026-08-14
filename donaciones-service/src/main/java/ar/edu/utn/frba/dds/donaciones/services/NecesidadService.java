package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NecesidadService {
	private final NecesidadRepository necesidadRepository;

	public NecesidadService(NecesidadRepository necesidadRepository){
		this.necesidadRepository = necesidadRepository;
	}

	public List<Necesidad> obtenerNecesidades(Long idEntidad){
		return necesidadRepository.obtenerNecesidadesPorEntidad(idEntidad);
	}

	public Necesidad crearNecesidad(Long idEntidad, NecesidadRequest request){
		this.validarNecesidadBody(request);

		try{
			necesidadRepository.buscarNecesidadPorId(request.id());
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya existe una necesidad con el ID:" + request.id());
 		} catch (ResponseStatusException exception){
			if(exception.getStatusCode() != HttpStatus.NOT_FOUND){
				throw exception;
			}
		}

		Necesidad necesidad = new Necesidad();
		necesidad.setId(request.id());
		necesidad.setIdEntidad(idEntidad);
		necesidad.setBienesPedidos(request.bienesPedidos());
		necesidad.setSubcategoria(request.subcategoria());
		necesidad.setDescripcion(request.descripcion());
		necesidad.setPeriodo(request.periodo());
		necesidad.setEsExtraordinaria((request.esExtraordinaria()));

		return necesidadRepository.guardarNecesidad(necesidad);
	}

	public Necesidad modificarNecesidad(Long idEntidad,Long idNecesidad, NecesidadRequest request){
		this.validarNecesidadBody(request);

		Necesidad necesidadExistente = necesidadRepository.buscarNecesidadPorId(idNecesidad);

		if(!necesidadExistente.getIdEntidad().equals(idEntidad)){
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La necesidad no pertenece a esta entidad");
		}

		Necesidad necesidadAModificar = new Necesidad();
		necesidadAModificar.setId(idNecesidad);
		necesidadAModificar.setIdEntidad(idEntidad);
		necesidadAModificar.setDescripcion(request.descripcion());
		necesidadAModificar.setPeriodo(request.periodo());
		necesidadAModificar.setEsExtraordinaria(request.esExtraordinaria());

		if (request.subcategoria() != null) {
			necesidadAModificar.setSubcategoria(request.subcategoria());
		} else {
			necesidadAModificar.setSubcategoria(necesidadExistente.getSubcategoria());
		}


		if(request.bienesPedidos() != null && !request.bienesPedidos().isEmpty()){
			necesidadAModificar.setBienesPedidos(request.bienesPedidos());
		} else {
			necesidadAModificar.setBienesPedidos(necesidadExistente.getBienesPedidos());
		}
		
		return necesidadRepository.modificarNecesidad(necesidadAModificar);
	}

	public Necesidad eliminarNecesidad(Long idEntidad, Long id){
		if(id == null || id <= 0){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la necesidad debe ser mayor a 0");
		}

		Necesidad necesidadAEliminar = necesidadRepository.buscarNecesidadPorId(id);

		if (!necesidadAEliminar.getIdEntidad().equals(idEntidad)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La necesidad no pertenece a esta entidad");
		}

		necesidadRepository.eliminarNecesidad(id);

		return necesidadAEliminar;
	}

	public void validarNecesidadBody(NecesidadRequest request) {
		if (request.id() == null || request.id() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la necesidad es obligatorio y debe ser mayor a cero");
		}
		if (request.descripcion() == null || request.descripcion().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripción no puede estar vacía");
		}
		if (!request.esExtraordinaria() && request.periodo() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las necesidades recurrentes deben tener un periodo");
		}
	}
}
