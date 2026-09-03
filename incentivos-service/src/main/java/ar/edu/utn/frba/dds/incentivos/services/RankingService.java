package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.rankings.EntradaRanking;
import ar.edu.utn.frba.dds.incentivos.domain.rankings.RankingMensual;
import ar.edu.utn.frba.dds.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.RankingRepository;
import jakarta.transaction.Transactional;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final MisionRepository misionRepository;
    private final DonanteRepository donanteRepository;
    private final RankingRepository rankingRepository;

    @Transactional
    public RankingMensual generarRanking(
            YearMonth periodo
    ) {

        if (periodo == null) {
            throw new IllegalArgumentException(
                    "El período no puede ser null"
            );
        }

        /*
         * Buscamos solamente las misiones que fueron
         * cumplidas durante el mes que se está cerrando.
         */
        List<MisionCumplida> misionesCumplidas =
                misionRepository
                        .obtenerMisionesCompletadasEnPeriodo(
                                periodo
                        );

        /*
         * Contamos cuántas misiones cumplió cada Donante.
         *
         * Ya no utilizamos un donanteId duplicado dentro
         * de MisionCumplida: navegamos por la relación
         * MisionCumplida -> Donante.
         */
        Map<UUID, Long> misionesPorDonante =
                misionesCumplidas.stream()
                        .collect(
                                Collectors.groupingBy(
                                        misionCumplida ->
                                                misionCumplida
                                                        .getDonante()
                                                        .getId(),
                                        Collectors.counting()
                                )
                        );

        /*
         * Ordenamos primero por cantidad de misiones
         * cumplidas de mayor a menor.
         *
         * Ante un empate usamos el UUID como criterio
         * determinístico para que el orden no cambie
         * arbitrariamente entre ejecuciones.
         */
        Map<UUID, Long> rankingOrdenado =
                misionesPorDonante.entrySet()
                        .stream()
                        .sorted(
                                Map.Entry
                                        .<UUID, Long>comparingByValue()
                                        .reversed()
                                        .thenComparing(
                                                entrada ->
                                                        entrada
                                                                .getKey()
                                                                .toString()
                                        )
                        )
                        .collect(
                                Collectors.toMap(
                                        Map.Entry::getKey,
                                        Map.Entry::getValue,
                                        (anterior, nuevo) -> anterior,
                                        LinkedHashMap::new
                                )
                        );

        int posicion = 1;

        List<EntradaRanking> entradas =
                new java.util.ArrayList<>();

        for (
                Map.Entry<UUID, Long> resultado
                : rankingOrdenado.entrySet()
        ) {

            Donante donante =
                    donanteRepository
                            .obtenerPorId(
                                    resultado.getKey()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalStateException(
                                                    "No existe el donante "
                                                            + resultado.getKey()
                                                            + " en el Servicio de Incentivos"
                                            )
                            );

            EntradaRanking entrada =
                    new EntradaRanking(
                            posicion,
                            donante,
                            resultado
                                    .getValue()
                                    .intValue(),
                            posicion <= 3
                    );

            entradas.add(
                    entrada
            );

            posicion++;
        }

        RankingMensual ranking =
                new RankingMensual(
                        periodo.getMonthValue(),
                        periodo.getYear(),
                        entradas
                );

        return rankingRepository.guardar(
                ranking
        );
    }

    public Optional<RankingMensual> obtenerRanking(
            int mes,
            int anio
    ) {

        validarPeriodo(
                mes,
                anio
        );

        return rankingRepository.obtener(
                mes,
                anio
        );
    }

    public List<RankingMensual> historial() {

        return rankingRepository
                .obtenerTodos();
    }

    public Optional<RankingMensual> ultimo() {

        return rankingRepository
                .obtenerUltimo();
    }

    private void validarPeriodo(
            int mes,
            int anio
    ) {

        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException(
                    "El mes debe estar entre 1 y 12"
            );
        }

        if (anio <= 0) {
            throw new IllegalArgumentException(
                    "El año debe ser mayor a cero"
            );
        }
    }
}