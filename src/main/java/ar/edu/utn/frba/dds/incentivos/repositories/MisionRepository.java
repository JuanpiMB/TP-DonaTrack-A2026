package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.models.entities.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.models.entities.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.models.entities.ProgresoMision;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class MisionRepository {

  private final List<MisionCumplida> misionesCumplidas = new ArrayList<>();
  private final List<ProgresoMision> progresos = new ArrayList<>();
  private final List<MetricasDonante> metricas = new ArrayList<>();

  public void guardarMisionCumplida(MisionCumplida misionCumplida) {
    misionesCumplidas.add(misionCumplida);
  }

  public List<MisionCumplida> obtenerMisionesCompletadasDeDonante(String donanteId) {
    return misionesCumplidas.stream()
        .filter(mc -> mc.getDonanteId().equals(donanteId))
        .collect(Collectors.toList());
  }

  public void guardarProgreso(ProgresoMision progreso) {
    progresos.add(progreso);
  }

  public Optional<ProgresoMision> obtenerProgresoDeDonante(String donanteId) {
    return progresos.stream()
        .filter(p -> p.getDonanteId().equals(donanteId))
        .findFirst();
  }

  public void guardarMetricas(MetricasDonante metricasDonante) {
    metricas.add(metricasDonante);
  }

  public Optional<MetricasDonante> obtenerMetricasDeDonante(String donanteId) {
    return metricas.stream()
        .filter(m -> m.getDonanteId().equals(donanteId))
        .findFirst();
  }
}