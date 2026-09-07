package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class InsigniaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public InsigniaObtenida guardar(
            InsigniaObtenida insigniaObtenida
    ) {

        if (insigniaObtenida == null) {
            throw new IllegalArgumentException(
                    "La insignia obtenida no puede ser null"
            );
        }

        /*
         * Si todavía no existe en persistencia,
         * merge también permite guardar la entidad.
         *
         * Si ya existe, actualiza su estado.
         */
        return entityManager.merge(
                insigniaObtenida
        );
    }

    public List<InsigniaObtenida> obtenerPorDonanteId(
            UUID donanteId
    ) {

        if (donanteId == null) {
            throw new IllegalArgumentException(
                    "El id del donante no puede ser null"
            );
        }

        return entityManager.createQuery(
                        """
                        SELECT io
                        FROM InsigniaObtenida io
                        WHERE io.donante.id = :donanteId
                        ORDER BY io.fechaObtencion DESC
                        """,
                        InsigniaObtenida.class
                )
                .setParameter(
                        "donanteId",
                        donanteId
                )
                .getResultList();
    }

    public Optional<InsigniaObtenida> obtenerDeDonante(
            UUID donanteId,
            String insigniaId
    ) {

        if (donanteId == null) {
            throw new IllegalArgumentException(
                    "El id del donante no puede ser null"
            );
        }

        if (insigniaId == null || insigniaId.isBlank()) {
            throw new IllegalArgumentException(
                    "El id de la insignia no puede estar vacío"
            );
        }

        return entityManager.createQuery(
                        """
                        SELECT io
                        FROM InsigniaObtenida io
                        WHERE io.donante.id = :donanteId
                          AND io.insignia.id = :insigniaId
                        """,
                        InsigniaObtenida.class
                )
                .setParameter(
                        "donanteId",
                        donanteId
                )
                .setParameter(
                        "insigniaId",
                        insigniaId
                )
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }
}