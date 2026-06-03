package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.models.entities.MetricaPorPeriodo;
import ar.edu.utn.frba.dds.incentivos.models.entities.MetricasDonante;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MetricasService {

  private final ProveedorActividadDonante proveedorActividad;

  public MetricasService(ProveedorActividadDonante proveedorActividad) {
    this.proveedorActividad = proveedorActividad;
  }

  public MetricasDonante calcular(Long donanteId) {
    if (donanteId == null || donanteId <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
    }

    List<ActividadDonacion> actividad = proveedorActividad.obtenerActividad(donanteId);
    YearMonth mesActual = YearMonth.now();

    int totalHistorico = actividad.size();

    int totalPeriodoActual = (int) actividad.stream()
        .filter(a -> YearMonth.from(a.fecha()).equals(mesActual))
        .count();

    int organizacionesAyudadas = (int) actividad.stream()
        .flatMap(a -> a.entidadesAsignadas().stream())
        .distinct()
        .count();

    List<MetricaPorPeriodo> historicoPorPeriodo = actividad.stream()
        .collect(Collectors.groupingBy(a -> YearMonth.from(a.fecha())))
        .entrySet().stream()
        .map(entrada -> new MetricaPorPeriodo(
            entrada.getKey().getMonthValue(),
            entrada.getKey().getYear(),
            entrada.getValue().size(),
            entrada.getValue().stream().mapToInt(ActividadDonacion::totalBienes).sum()))
        .sorted(Comparator.comparingInt(MetricaPorPeriodo::getAnio)
            .thenComparingInt(MetricaPorPeriodo::getMes))
        .toList();

    // TODO job ranking
    int posicionRanking = 0;

    return new MetricasDonante(donanteId, totalHistorico, totalPeriodoActual,
        organizacionesAyudadas, posicionRanking, historicoPorPeriodo);
  }
}
