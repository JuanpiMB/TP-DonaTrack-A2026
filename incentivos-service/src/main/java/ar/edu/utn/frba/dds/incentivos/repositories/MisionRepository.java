package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoCategoria;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class MisionRepository {

  @PersistenceContext
  private EntityManager entityManager;

  public void guardarMisionCumplida(MisionCumplida misionCumplida) {
    entityManager.persist(misionCumplida);
  }

  public List<MisionCumplida> obtenerMisionesCompletadasDeDonante(
          UUID donanteId
  ) {
    return entityManager.createQuery(
                    """
                    SELECT mc
                    FROM MisionCumplida mc
                    WHERE mc.donanteId = :donanteId
                    """,
                    MisionCumplida.class
            )
            .setParameter("donanteId", donanteId)
            .getResultList();
  }

  public void guardarProgreso(ProgresoMision progreso) {
    if (progreso.getIdProgresoMision() == null) {
      entityManager.persist(progreso);
    } else {
      entityManager.merge(progreso);
    }
  }

  public Optional<ProgresoMision> obtenerProgresoDeDonante(
          UUID donanteId
  ) {
    return entityManager.createQuery(
                    """
                    SELECT p
                    FROM ProgresoMision p
                    WHERE p.donanteId = :donanteId
                    """,
                    ProgresoMision.class
            )
            .setParameter("donanteId", donanteId)
            .setMaxResults(1)
            .getResultStream()
            .findFirst();
  }

  public void guardarMetricas(MetricasDonante metricasDonante) {
    entityManager.merge(metricasDonante);
  }

  public Optional<MetricasDonante> obtenerMetricasDeDonante(
          UUID donanteId
  ) {
    return Optional.ofNullable(
            entityManager.find(MetricasDonante.class, donanteId)
    );
  }

  public List<ProgresoMision> obtenerProgresosActivosDeDonante(
          UUID donanteId
  ) {
    return entityManager.createQuery(
                    """
                    SELECT p
                    FROM ProgresoMision p
                    WHERE p.donanteId = :donanteId
                    """,
                    ProgresoMision.class
            )
            .setParameter("donanteId", donanteId)
            .getResultList();
  }

  public void removerProgreso(ProgresoMision progreso) {
    ProgresoMision progresoGestionado = entityManager.contains(progreso)
            ? progreso
            : entityManager.merge(progreso);

    entityManager.remove(progresoGestionado);
  }

  public void guardarCategoria(Categoria categoria) {
    if (categoria.getIdCategoria() == null) {
      entityManager.persist(categoria);
    } else {
      entityManager.merge(categoria);
    }
  }

  public Optional<Categoria> obtenerCategoriaSiguiente(Categoria actual) {
    return entityManager.createQuery(
                    """
                    SELECT c
                    FROM Categoria c
                    WHERE c.nivel = :nivel
                    """,
                    Categoria.class
            )
            .setParameter("nivel", actual.getNivel() + 1)
            .setMaxResults(1)
            .getResultStream()
            .findFirst();
  }

  public void guardarProgresoCategoria(
          ProgresoCategoria progresoCategoria
  ) {
    entityManager.merge(progresoCategoria);
  }

  public Optional<ProgresoCategoria> obtenerProgresoCategoria(
          UUID donanteId
  ) {
    return Optional.ofNullable(
            entityManager.find(ProgresoCategoria.class, donanteId)
    );
  }
}