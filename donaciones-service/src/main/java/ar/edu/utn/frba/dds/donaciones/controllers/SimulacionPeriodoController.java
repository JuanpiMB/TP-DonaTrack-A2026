package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.services.NecesidadService;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/entidades/{idEntidad}/necesidades/{idNecesidad}/fin-de-periodo")
@PreAuthorize("hasRole('ADMIN')")
@ConditionalOnProperty(name = "demo.simular-periodos", havingValue = "true")
public class SimulacionPeriodoController {
	private final NecesidadService necesidadService;

	public SimulacionPeriodoController(NecesidadService necesidadService) {
		this.necesidadService = necesidadService;
	}

	// Solo para la demo: la entidad (o el admin) adelanta el tiempo para ver la renovación
	@PostMapping
	@PreAuthorize("hasRole('ADMIN') or (hasRole('ENTIDAD') and #idEntidad.toString() == authentication.details)")
	public ResponseEntity<Void> simularFinDePeriodo(
			@PathVariable UUID idEntidad,
			@PathVariable UUID idNecesidad) {

		necesidadService.simularFinDePeriodo(idEntidad, idNecesidad);
		return ResponseEntity.noContent().build();
	}
}
