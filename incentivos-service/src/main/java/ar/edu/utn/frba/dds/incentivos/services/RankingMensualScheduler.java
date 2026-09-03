package ar.edu.utn.frba.dds.incentivos.services;

import java.time.YearMonth;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RankingMensualScheduler {

    private static final ZoneId ZONA_HORARIA =
            ZoneId.of("America/Argentina/Buenos_Aires");

    private final RankingService rankingService;

    /*
     * Se ejecuta el día 1 de cada mes a las 00:05.
     *
     * En ese momento genera y persiste el ranking
     * correspondiente al mes que acaba de finalizar.
     *
     * Ejemplo:
     *
     * 01/09/2026 00:05
     *          ↓
     * genera ranking de agosto de 2026.
     */
    @Scheduled(
            cron = "0 5 0 1 * *",
            zone = "America/Argentina/Buenos_Aires"
    )
    public void generarRankingDelMesAnterior() {

        YearMonth periodoCerrado =
                YearMonth
                        .now(ZONA_HORARIA)
                        .minusMonths(1);

        rankingService.generarRanking(
                periodoCerrado
        );
    }
}