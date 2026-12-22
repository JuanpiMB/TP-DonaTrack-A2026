package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.actividad.ActividadDonacion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class ActividadDonacionRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public ActividadDonacion guardar(ActividadDonacion actividad) {
        if (actividad.getIdActividad() == null) {
            entityManager.persist(actividad);
            return actividad;
        }

        return entityManager.merge(actividad);
    }

    public Optional<ActividadDonacion> obtenerPorDonacionId(UUID donacionId) {
        return entityManager.createQuery(
                        """
                        SELECT a
                        FROM ActividadDonacion a
                        WHERE a.donacionId = :donacionId
                        """,
                        ActividadDonacion.class
                )
                .setParameter("donacionId", donacionId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    public List<ActividadDonacion> obtenerPorDonanteId(UUID donanteId) {
        return entityManager.createQuery(
                        """
                        SELECT a
                        FROM ActividadDonacion a
                        WHERE a.donanteId = :donanteId
                        ORDER BY a.fecha ASC
                        """,
                        ActividadDonacion.class
                )
                .setParameter("donanteId", donanteId)
                .getResultList();
    }

    public boolean existePorDonacionId(UUID donacionId) {
        Long cantidad = entityManager.createQuery(
                        """
                        SELECT COUNT(a)
                        FROM ActividadDonacion a
                        WHERE a.donacionId = :donacionId
                        """,
                        Long.class
                )
                .setParameter("donacionId", donacionId)
                .getSingleResult();

        return cantidad > 0;
    }
}