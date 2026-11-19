package ar.edu.utn.frba.dds.donaciones.jobs;

import ar.edu.utn.frba.dds.donaciones.services.MatchmakingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
public class GeneracionPropuestasJob {

    private final MatchmakingService matchmakingService;

    public GeneracionPropuestasJob(MatchmakingService matchmakingService) {
        this.matchmakingService = matchmakingService;
    }

   @Scheduled(fixedRateString = "${asignacion.job.fixed-rate-ms}")
   //@Scheduled(cron = "${asignacion.job.cron:0 0 3 * * *}")
    public void ejecutarAsignacion() {
        System.out.println("⏰ [GENERACION PROPUESTAS JOB] Iniciando generación de propuestas de asignación...");

        MatchmakingService.ResultadoMatchmaking resultado = matchmakingService.ejecutar();

        if (resultado.procesadas() == 0) {
            System.out.println("✅ [GENERACION PROPUESTAS JOB] No hay donaciones en depósito sin propuesta.");
            return;
        }

        System.out.println("🏁 [GENERACION PROPUESTAS JOB] Procesadas: " + resultado.procesadas()
                + ". Propuestas generadas: " + resultado.generadas()
                + " (las resultantes sin necesidades compatibles quedan sin propuesta hasta que aparezca una).");
    }
}
