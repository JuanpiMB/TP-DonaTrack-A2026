package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class MisionRepository {

  @PersistenceContext
  private EntityManager entityManager;

  public void guardarMisionCumplida(
          MisionCumplida misionCumplida
  ) {

    entityManager.persist(
            misionCumplida
    );
  }

  public List<MisionCumplida>
  obtenerMisionesCompletadasDeDonante(
          UUID donanteId
  ) {

    return entityManager.createQuery(
                    """
                    SELECT mc
                    FROM MisionCumplida mc
                    WHERE mc.donante.id = :donanteId
                    ORDER BY mc.fechaCumplimiento DESC
                    """,
                    MisionCumplida.class
            )
            .setParameter(
                    "donanteId",
                    donanteId
            )
            .getResultList();
  }

  /*
   * Devuelve las misiones cumplidas dentro de un
   * período mensual determinado.
   *
   * Se utiliza para generar RankingMensual.
   */
  public List<MisionCumplida>
  obtenerMisionesCompletadasEnPeriodo(
          YearMonth periodo
  ) {

    if (periodo == null) {
      throw new IllegalArgumentException(
              "El período no puede ser null"
      );
    }

    LocalDateTime inicio =
            periodo
                    .atDay(1)
                    .atStartOfDay();

    LocalDateTime fin =
            periodo
                    .plusMonths(1)
                    .atDay(1)
                    .atStartOfDay();

    return entityManager.createQuery(
                    """
                    SELECT mc
                    FROM MisionCumplida mc
                    WHERE mc.fechaCumplimiento >= :inicio
                      AND mc.fechaCumplimiento < :fin
                    """,
                    MisionCumplida.class
            )
            .setParameter(
                    "inicio",
                    inicio
            )
            .setParameter(
                    "fin",
                    fin
            )
            .getResultList();
  }

  public void guardarProgreso(
          ProgresoMision progreso
  ) {

    if (
            progreso.getIdProgresoMision()
                    == null
    ) {

      entityManager.persist(
              progreso
      );

    } else {

      entityManager.merge(
              progreso
      );
    }
  }

  public Optional<ProgresoMision>
  obtenerProgresoDeDonante(
          UUID donanteId
  ) {

    return entityManager.createQuery(
                    """
                    SELECT p
                    FROM ProgresoMision p
                    WHERE p.donante.id = :donanteId
                    """,
                    ProgresoMision.class
            )
            .setParameter(
                    "donanteId",
                    donanteId
            )
            .setMaxResults(1)
            .getResultStream()
            .findFirst();
  }

  public List<ProgresoMision>
  obtenerProgresosActivosDeDonante(
          UUID donanteId
  ) {

    return entityManager.createQuery(
                    """
                    SELECT p
                    FROM ProgresoMision p
                    WHERE p.donante.id = :donanteId
                    """,
                    ProgresoMision.class
            )
            .setParameter(
                    "donanteId",
                    donanteId
            )
            .getResultList();
  }

  public void removerProgreso(
          ProgresoMision progreso
  ) {

    ProgresoMision progresoGestionado =
            entityManager.contains(
                    progreso
            )
                    ? progreso
                    : entityManager.merge(
                    progreso
            );

    entityManager.remove(
            progresoGestionado
    );
  }

  public void guardarCategoria(
          Categoria categoria
  ) {

    if (
            categoria.getIdCategoria()
                    == null
    ) {

      entityManager.persist(
              categoria
      );

    } else {

      entityManager.merge(
              categoria
      );
    }
  }

  public Optional<Categoria>
  obtenerCategoriaInicial() {

    return entityManager.createQuery(
                    """
                    SELECT c
                    FROM Categoria c
                    ORDER BY c.nivel ASC
                    """,
                    Categoria.class
            )
            .setMaxResults(1)
            .getResultStream()
            .findFirst();
  }

  public Optional<Categoria>
  obtenerCategoriaSiguiente(
          Categoria actual
  ) {

    return entityManager.createQuery(
                    """
                    SELECT c
                    FROM Categoria c
                    WHERE c.nivel = :nivel
                    """,
                    Categoria.class
            )
            .setParameter(
                    "nivel",
                    actual.getNivel() + 1
            )
            .setMaxResults(1)
            .getResultStream()
            .findFirst();
  }

  public Optional<Mision>
  obtenerPrimeraMision(
          Categoria categoria
  ) {

    Categoria categoriaGestionada =
            entityManager.find(
                    Categoria.class,
                    categoria.getIdCategoria()
            );

    if (
            categoriaGestionada == null
                    || categoriaGestionada
                    .getListaMisiones()
                    == null
                    || categoriaGestionada
                    .getListaMisiones()
                    .isEmpty()
    ) {

      return Optional.empty();
    }

    return Optional.of(
            categoriaGestionada
                    .getListaMisiones()
                    .get(0)
    );
  }

  public Optional<Mision>
  obtenerMisionSiguiente(
          Mision misionActual
  ) {

    if (
            misionActual == null
                    || misionActual.getCategoria()
                    == null
                    || misionActual.getIdMision()
                    == null
    ) {

      return Optional.empty();
    }

    Categoria categoriaGestionada =
            entityManager.find(
                    Categoria.class,
                    misionActual
                            .getCategoria()
                            .getIdCategoria()
            );

    if (
            categoriaGestionada == null
                    || categoriaGestionada
                    .getListaMisiones()
                    == null
    ) {

      return Optional.empty();
    }

    List<Mision> misiones =
            categoriaGestionada
                    .getListaMisiones();

    for (
            int i = 0;
            i < misiones.size();
            i++
    ) {

      Mision mision =
              misiones.get(i);

      if (
              misionActual
                      .getIdMision()
                      .equals(
                              mision.getIdMision()
                      )
      ) {

        int indiceSiguiente =
                i + 1;

        if (
                indiceSiguiente
                        < misiones.size()
        ) {

          return Optional.of(
                  misiones.get(
                          indiceSiguiente
                  )
          );
        }

        return Optional.empty();
      }
    }

    return Optional.empty();
  }

  public MetricasDonante guardarMetricas(
          MetricasDonante metricasDonante
  ) {

    MetricasDonante existente =
            entityManager.find(
                    MetricasDonante.class,
                    metricasDonante.getDonanteId()
            );

    if (existente == null) {

      entityManager.persist(
              metricasDonante
      );

      return metricasDonante;
    }

    existente.actualizar(
            metricasDonante.getTotalHistorico(),
            metricasDonante.getTotalPeriodoActual(),
            metricasDonante.getOrganizacionesAyudadas(),
            metricasDonante.getPosicionRanking(),
            metricasDonante.getHistoricoPorPeriodo()
    );

    return existente;
  }

  public Optional<MetricasDonante>
  obtenerMetricasDeDonante(
          UUID donanteId
  ) {

    return Optional.ofNullable(
            entityManager.find(
                    MetricasDonante.class,
                    donanteId
            )
    );
  }
}