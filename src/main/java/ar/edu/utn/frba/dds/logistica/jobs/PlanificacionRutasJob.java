package ar.edu.utn.frba.dds.logistica.jobs;

import ar.edu.utn.frba.dds.logistica.services.PlanificacionRutasService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PlanificacionRutasJob {

  private final PlanificacionRutasService planificacionRutasService;

  public PlanificacionRutasJob(PlanificacionRutasService planificacionRutasService) {
    this.planificacionRutasService = planificacionRutasService;
  }

  @Scheduled(cron = "${planificacion.rutas.cron:0 0 3 * * *}")
  public void ejecutarPlanificacion() {
    System.out.println("⏰ [PLANIFICACION RUTAS JOB] Iniciando planificación de rutas...");
    planificacionRutasService.planificarJornadaSiguiente();
    System.out.println("🏁 [PLANIFICACION RUTAS JOB] Tarea finalizada.");
  }
}
