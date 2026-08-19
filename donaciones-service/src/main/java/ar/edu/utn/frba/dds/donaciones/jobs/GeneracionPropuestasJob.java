package ar.edu.utn.frba.dds.donaciones.jobs;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.CompatibilidadSemantica;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.PrioridadSubAtendidos;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.services.MatchmakingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GeneracionPropuestasJob {

    private final DonacionRepository donacionRepository;
    private final MatchmakingService matchmakingService;

    public GeneracionPropuestasJob(DonacionRepository donacionRepository, MatchmakingService matchmakingService) {
        this.donacionRepository = donacionRepository;
        this.matchmakingService = matchmakingService;
    }

   @Scheduled(fixedRate = 60000)
   //@Scheduled(cron = "${asignacion.job.cron:0 0 3 * * *}")
    public void ejecutarAsignacion() {
        System.out.println("⏰ [GENERACION PROPUESTAS JOB] Iniciando generación de propuestas de asignación...");

        List<Algoritmo> algoritmos = List.of(new CompatibilidadSemantica(), new PrioridadSubAtendidos());

        List<Donacion> pendientes = donacionRepository.obtenerDonaciones().stream()
                .filter(this::tieneBienesEnDeposito)
                .toList();

        if (pendientes.isEmpty()) {
            System.out.println("✅ [GENERACION PROPUESTAS JOB] No hay donaciones en depósito para asignar.");
            return;
        }

        System.out.println("🔍 [GENERACION PROPUESTAS JOB] Se procesarán " + pendientes.size() + " donaciones.");
        for (Donacion donacion : pendientes) {
            matchmakingService.ejecutarMatchmaking(algoritmos, donacion);
            System.out.println("📦 Propuestas generadas para la donación " + donacion.getIdDonacion());
        }

        System.out.println("🏁 [GENERACION PROPUESTAS JOB] Tarea finalizada con éxito.");
    }

    private boolean tieneBienesEnDeposito(Donacion donacion) {
        return donacion.getDonacionesResultantes().stream()
                .map(DonacionResultante::getEstado)
                .anyMatch(estado -> estado == EstadoDonacion.EN_DEPOSITO);
    }
}
