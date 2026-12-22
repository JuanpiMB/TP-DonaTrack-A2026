package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.services.NecesidadService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/entidades/{idEntidad}/necesidades")
@PreAuthorize("hasRole('ADMIN')")
public class NecesidadController {
	private final NecesidadService necesidadService;

	public NecesidadController(NecesidadService necesidadService){
		this.necesidadService = necesidadService;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'DONANTE') or (hasRole('ENTIDAD') and #idEntidad.toString() == authentication.details)")
	public ResponseEntity<?> obtenerNecesidades(@PathVariable UUID idEntidad){
		List<Necesidad> necesidades = necesidadService.obtenerNecesidades(idEntidad);
		return ResponseEntity.ok(Map.of("status", "success", "data", necesidades));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN') or (hasRole('ENTIDAD') and #idEntidad.toString() == authentication.details)")
	public ResponseEntity<?> crearNecesidad(
			@PathVariable UUID idEntidad,
			@Valid @RequestBody NecesidadRequest request) {

		Necesidad necesidadCreada = necesidadService.crearNecesidad(idEntidad, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "success", "data", necesidadCreada));
	}

	@PatchMapping("/{idNecesidad}")
	@PreAuthorize("hasRole('ADMIN') or (hasRole('ENTIDAD') and #idEntidad.toString() == authentication.details)")
	public ResponseEntity<?> modificarNecesidad(
			@PathVariable UUID idEntidad,
			@PathVariable UUID idNecesidad,
			@Valid @RequestBody NecesidadRequest request){
		Necesidad necesidadModificada = necesidadService.modificarNecesidad(idEntidad, idNecesidad, request);
		return ResponseEntity.status(HttpStatus.OK).body(Map.of("status", "success", "data", necesidadModificada));
	}

	@DeleteMapping("/{idNecesidad}")
	@PreAuthorize("hasRole('ADMIN') or (hasRole('ENTIDAD') and #idEntidad.toString() == authentication.details)")
	public ResponseEntity<?> eliminarNecesidad(
			@PathVariable UUID idEntidad,
			@PathVariable UUID idNecesidad) {

		Necesidad necesidadEliminada = necesidadService.eliminarNecesidad(idEntidad, idNecesidad);
		return ResponseEntity.status(HttpStatus.OK).body(Map.of("status", "success", "data", necesidadEliminada));
	}

}
