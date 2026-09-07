package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricaPorPeriodo;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import java.util.List;
import java.util.UUID;

public record MetricasDonanteResponse(
    UUID donanteId,
    int totalHistorico,
    int totalPeriodoActual,
    int organizacionesAyudadas,
    int posicionRanking,
    List<MetricaPorPeriodoResponse> historicoPorPeriodo
) {

  public static MetricasDonanteResponse from(MetricasDonante metricasDonante) {

    List<MetricaPorPeriodoResponse> historico = metricasDonante.getHistoricoPorPeriodo()
        .stream()
        .map(MetricaPorPeriodoResponse::from)
        .toList();

    return new MetricasDonanteResponse(
        metricasDonante.getDonanteId(),
        metricasDonante.getTotalHistorico(),
        metricasDonante.getTotalPeriodoActual(),
        metricasDonante.getOrganizacionesAyudadas(),
        metricasDonante.getPosicionRanking(),
        historico
    );
  }

  public record MetricaPorPeriodoResponse(
      int anio,
      int mes,
      int totalDonaciones,
      int totalBienes
  ) {

    public static MetricaPorPeriodoResponse from(MetricaPorPeriodo metrica) {
      return new MetricaPorPeriodoResponse(
          metrica.getAnio(),
          metrica.getMes(),
          metrica.getTotalDonaciones(),
          metrica.getTotalBienes()
      );
    }
  }
}
