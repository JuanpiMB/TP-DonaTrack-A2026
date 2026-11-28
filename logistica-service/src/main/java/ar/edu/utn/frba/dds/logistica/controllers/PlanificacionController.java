package ar.edu.utn.frba.dds.logistica.controllers;

import ar.edu.utn.frba.dds.logistica.domain.planificacion.SolicitudPlanificacion;
import ar.edu.utn.frba.dds.logistica.services.PlanificacionRutasService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Disparo manual de lo que normalmente hacen el job nocturno y el callback del planificador
@RestController
@RequestMapping("/rutas/planificacion")
@PreAuthorize("hasRole('ADMIN')")
public class PlanificacionController {

  private final PlanificacionRutasService planificacionRutasService;

  public PlanificacionController(PlanificacionRutasService planificacionRutasService) {
    this.planificacionRutasService = planificacionRutasService;
  }

  @PostMapping
  public ResponseEntity<?> planificar() {
    List<SolicitudPlanificacion> solicitudes = planificacionRutasService.planificarJornadaSiguiente();
    int donaciones = solicitudes.stream()
        .mapToInt(solicitud -> solicitud.getIdsDonaciones().size())
        .sum();

    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", Map.of("lotes", solicitudes.size(), "donaciones", donaciones)
    ));
  }

  @PostMapping("/resultados")
  public ResponseEntity<?> traerResultados() {
    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", planificacionRutasService.traerResultadosPendientes()
    ));
  }

  // Donaciones asignadas que siguen sin ruta y el motivo, para avisarle al admin
  @GetMapping("/sin-ruta")
  public ResponseEntity<?> donacionesSinRuta() {
    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", planificacionRutasService.donacionesSinRuta()
    ));
  }
}
