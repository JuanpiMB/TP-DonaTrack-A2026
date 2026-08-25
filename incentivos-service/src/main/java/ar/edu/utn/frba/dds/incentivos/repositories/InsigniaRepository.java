package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class InsigniaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public InsigniaObtenida guardar(InsigniaObtenida insigniaObtenida) {
        return entityManager.merge(insigniaObtenida);
    }

    public List<InsigniaObtenida> obtenerPorDonanteId(UUID donanteId) {
        return entityManager.createQuery(
                        """
                        SELECT io
                        FROM InsigniaObtenida io
                        WHERE io.donanteId = :donanteId
                        ORDER BY io.fechaObtencion DESC
                        """,
                        InsigniaObtenida.class
                )
                .setParameter("donanteId", donanteId)
                .getResultList();
    }
}