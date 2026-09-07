package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricaPorPeriodo;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.RankingRepository;
import jakarta.transaction.Transactional;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MetricasService {

    private final ProveedorActividadDonante proveedorActividad;
    private final MisionRepository misionRepository;
    private final DonanteRepository donanteRepository;
    private final RankingRepository rankingRepository;

    public MetricasService(
            ProveedorActividadDonante proveedorActividad,
            MisionRepository misionRepository,
            DonanteRepository donanteRepository,
            RankingRepository rankingRepository
    ) {

        this.proveedorActividad =
                proveedorActividad;

        this.misionRepository =
                misionRepository;

        this.donanteRepository =
                donanteRepository;

        this.rankingRepository =
                rankingRepository;
    }

    @Transactional
    public MetricasDonante calcular(
            UUID donanteId
    ) {

        if (donanteId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El id del donante no puede estar vacío"
            );
        }

        Donante donante =
                donanteRepository
                        .obtenerPorId(donanteId)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "El donante no existe en el Servicio de Incentivos"
                                        )
                        );

        List<ActividadDonacion> actividad =
                proveedorActividad.obtenerActividad(
                        donanteId
                );

        YearMonth mesActual =
                YearMonth.now();

        int totalHistorico =
                actividad.size();

        int totalPeriodoActual =
                (int) actividad.stream()
                        .filter(
                                actividadDonacion ->
                                        YearMonth
                                                .from(
                                                        actividadDonacion.fecha()
                                                )
                                                .equals(
                                                        mesActual
                                                )
                        )
                        .count();

        int organizacionesAyudadas =
                (int) actividad.stream()
                        .flatMap(
                                actividadDonacion ->
                                        actividadDonacion
                                                .entidadesAsignadas()
                                                .stream()
                        )
                        .distinct()
                        .count();

        List<MetricaPorPeriodo> historicoPorPeriodo =
                actividad.stream()
                        .collect(
                                Collectors.groupingBy(
                                        actividadDonacion ->
                                                YearMonth.from(
                                                        actividadDonacion.fecha()
                                                )
                                )
                        )
                        .entrySet()
                        .stream()
                        .map(
                                entrada ->
                                        new MetricaPorPeriodo(
                                                entrada
                                                        .getKey()
                                                        .getMonthValue(),

                                                entrada
                                                        .getKey()
                                                        .getYear(),

                                                entrada
                                                        .getValue()
                                                        .size(),

                                                entrada
                                                        .getValue()
                                                        .stream()
                                                        .mapToInt(
                                                                ActividadDonacion::totalBienes
                                                        )
                                                        .sum()
                                        )
                        )
                        .sorted(
                                Comparator
                                        .comparingInt(
                                                MetricaPorPeriodo::getAnio
                                        )
                                        .thenComparingInt(
                                                MetricaPorPeriodo::getMes
                                        )
                        )
                        .toList();

        int posicionRanking =
                obtenerPosicionEnUltimoRanking(
                        donanteId
                );

        MetricasDonante metricas =
                new MetricasDonante(
                        donante,
                        totalHistorico,
                        totalPeriodoActual,
                        organizacionesAyudadas,
                        posicionRanking,
                        historicoPorPeriodo
                );

        return misionRepository.guardarMetricas(
                metricas
        );
    }

    private int obtenerPosicionEnUltimoRanking(
            UUID donanteId
    ) {

        return rankingRepository
                .obtenerUltimo()
                .flatMap(
                        ranking ->
                                ranking
                                        .getEntradas()
                                        .stream()
                                        .filter(
                                                entrada ->
                                                        entrada
                                                                .getDonante()
                                                                .getId()
                                                                .equals(
                                                                        donanteId
                                                                )
                                        )
                                        .findFirst()
                )
                .map(
                        entrada ->
                                entrada.getPosicion()
                )
                .orElse(0);
    }
}