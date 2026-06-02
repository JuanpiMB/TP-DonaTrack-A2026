package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.dds.incentivos.models.entities.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.models.entities.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.models.entities.ProgresoCategoria;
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
  private final List<Categoria> categorias = new ArrayList<>();
  private final List<ProgresoCategoria> progresoCategorias = new ArrayList<>();

  public void guardarMisionCumplida(MisionCumplida misionCumplida) {
    misionesCumplidas.add(misionCumplida);
  }

  public List<MisionCumplida> obtenerMisionesCompletadasDeDonante(Long donanteId) {
    return misionesCumplidas.stream()
        .filter(mc -> mc.getDonanteId().equals(donanteId))
        .collect(Collectors.toList());
  }

  public void guardarProgreso(ProgresoMision progreso) {
    progresos.add(progreso);
  }

  public Optional<ProgresoMision> obtenerProgresoDeDonante(Long donanteId) {
    return progresos.stream()
        .filter(p -> p.getDonanteId().equals(donanteId))
        .findFirst();
  }

  public void guardarMetricas(MetricasDonante metricasDonante) {
    metricas.add(metricasDonante);
  }

  public Optional<MetricasDonante> obtenerMetricasDeDonante(Long donanteId) {
    return metricas.stream()
        .filter(m -> m.getDonanteId().equals(donanteId))
        .findFirst();
  }

  public List<ProgresoMision> obtenerProgresosActivosDeDonante(Long donanteId) {
    return progresos.stream()
            .filter(p -> p.getDonanteId().equals(donanteId))
            .collect(Collectors.toList());
  }

  public void removerProgreso(ProgresoMision progreso) {
    progresos.remove(progreso);
  }

  public void guardarCategoria(Categoria categoria) {
    categorias.add(categoria);
  }

  public Optional<Categoria> obtenerCategoriaSiguiente(Categoria actual) {
    return categorias.stream()
        .filter(c -> c.getNivel().equals(actual.getNivel() + 1))
        .findFirst();
  }

  public void guardarProgresoCategoria(ProgresoCategoria progresoCategoria) {
    progresoCategorias.add(progresoCategoria);
  }

  public Optional<ProgresoCategoria> obtenerProgresoCategoria(Long donanteId) {
    return progresoCategorias.stream()
        .filter(pc -> pc.getDonanteId().equals(donanteId))
        .findFirst();
  }

}