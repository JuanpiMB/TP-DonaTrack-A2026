package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.rankings.RankingMensual;
import ar.edu.utn.frba.dds.incentivos.domain.rankings.RankingMensualId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class RankingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public RankingMensual guardar(RankingMensual ranking) {
        return entityManager.merge(ranking);
    }

    public Optional<RankingMensual> obtener(int mes, int anio) {
        RankingMensualId id = new RankingMensualId(mes, anio);

        return Optional.ofNullable(
                entityManager.find(RankingMensual.class, id)
        );
    }

    public List<RankingMensual> obtenerTodos() {
        return entityManager.createQuery(
                        """
                        SELECT r
                        FROM RankingMensual r
                        ORDER BY r.anio DESC, r.mes DESC
                        """,
                        RankingMensual.class
                )
                .getResultList();
    }

    public Optional<RankingMensual> obtenerUltimo() {
        return entityManager.createQuery(
                        """
                        SELECT r
                        FROM RankingMensual r
                        ORDER BY r.anio DESC, r.mes DESC
                        """,
                        RankingMensual.class
                )
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }
}