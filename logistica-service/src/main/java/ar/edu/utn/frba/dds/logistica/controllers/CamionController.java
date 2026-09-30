package ar.edu.utn.frba.dds.logistica.controllers;


import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.requests.CamionRequest;
import ar.edu.utn.frba.dds.logistica.services.CamionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/camiones")
@PreAuthorize("hasRole('ADMIN')")
public class CamionController {
	private final CamionService camionService;

	public CamionController(CamionService camionService) {
		this.camionService = camionService;
	}

	@GetMapping
	public ResponseEntity<?> obtenerCamiones(){
		List<Camion> camiones = camionService.obtenerCamiones();

		return ResponseEntity.ok(Map.of(
				"status", "sucess",
				"data", camiones
		));
	}

	@GetMapping("/{idCamion}")
	public ResponseEntity<?> obtenerCamion(@PathVariable UUID idCamion){
		Camion camion = camionService.obtenerCamion(idCamion);

		return ResponseEntity.ok(Map.of(
				"status", "sucess",
				"data", camion
		));
	}

	@PostMapping
	public ResponseEntity<?> crearCamion(@Valid @RequestBody CamionRequest request){
		Camion camionCreado = camionService.crearCamion(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
				"status", "sucess",
				"data", camionCreado
		));
	}

	@PutMapping("/{idCamion}")
	public ResponseEntity<?> modificarCamion(
			@PathVariable UUID idCamion,
			@Valid @RequestBody CamionRequest request
		) {
		Camion camionModificado = camionService.modificarCamion(idCamion, request);

		return ResponseEntity.ok(Map.of(
				"status", "sucess",
				"data", camionModificado
		));
	}

	@DeleteMapping("/{idCamion}")
	public ResponseEntity<?> eliminarCamion(@PathVariable UUID idCamion){
		Camion camionEliminado = camionService.eliminarCamion(idCamion);

		return ResponseEntity.ok(Map.of(
				"status", "sucess",
				"data", camionEliminado
		));
	}
}
