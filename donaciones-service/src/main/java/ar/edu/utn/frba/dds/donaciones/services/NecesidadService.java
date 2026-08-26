package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NecesidadService {
	private NecesidadRepository necesidadRepository;
	private EntidadBeneficiariaService entidadBeneficiariaService;

	public NecesidadService(NecesidadRepository necesidadRepository){
		this.necesidadRepository = necesidadRepository;
	}

	public List<Necesidad> obtenerNecesidades(UUID idEntidad){
		return necesidadRepository.buscarPorEntidad(idEntidad);
	}

	public Necesidad crearNecesidad(UUID idEntidad, NecesidadRequest request){
		this.validarNecesidadBody(request);

		if (necesidadRepository.existsById(request.id())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya existe una necesidad con el ID:" + request.id());
		}

		Necesidad necesidad = new Necesidad();
		EntidadBeneficiaria entidad = this.entidadBeneficiariaService.obtenerEntidad(idEntidad);
		necesidad.setEntidad(entidad);
		necesidad.setBienesPedidos(request.bienesPedidos());
		necesidad.setSubcategoria(request.subcategoria());
		necesidad.setDescripcion(request.descripcion());
		necesidad.setPeriodo(request.periodo());
		necesidad.setEsExtraordinaria((request.esExtraordinaria()));

		return necesidadRepository.save(necesidad);
	}

	public Necesidad modificarNecesidad(UUID idEntidad, UUID idNecesidad, NecesidadRequest request){
		this.validarNecesidadBody(request);

		Necesidad necesidadExistente = this.buscarNecesidadPorId(idNecesidad);

		if(!necesidadExistente.getEntidad().getId_entidad_beneficiaria().equals(idEntidad)){
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La necesidad no pertenece a esta entidad");
		}

		Necesidad necesidadAModificar = new Necesidad();
		EntidadBeneficiaria entidad = this.entidadBeneficiariaService.obtenerEntidad(idEntidad);
		necesidadAModificar.setEntidad(entidad);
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
		
		return necesidadRepository.save(necesidadAModificar);
	}

	public Necesidad eliminarNecesidad(UUID idEntidad, UUID id){
		if(id == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la necesidad debe ser mayor a 0");
		}

		Necesidad necesidadAEliminar = this.buscarNecesidadPorId(id);

		if (!necesidadAEliminar.getEntidad().getId_entidad_beneficiaria().equals(idEntidad)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La necesidad no pertenece a esta entidad");
		}

		necesidadRepository.deleteById(id);

		return necesidadAEliminar;
	}

	private Necesidad buscarNecesidadPorId(UUID id){
		return necesidadRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La necesidad no fue encontrada"));
	}

	public void validarNecesidadBody(NecesidadRequest request) {
		if (request.id() == null) {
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
