package ar.edu.utn.frba.dds.incentivos.repositories;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class DonanteRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Donante guardar(
            Donante donante
    ) {

        if (donante == null) {
            throw new IllegalArgumentException(
                    "El donante no puede ser null"
            );
        }

        if (donante.getId() == null) {
            throw new IllegalArgumentException(
                    "El id del donante no puede ser null"
            );
        }

        Donante existente =
                entityManager.find(
                        Donante.class,
                        donante.getId()
                );

        if (existente == null) {

            entityManager.persist(
                    donante
            );

            return donante;
        }

        return entityManager.merge(
                donante
        );
    }

    public Optional<Donante> obtenerPorId(
            UUID donanteId
    ) {

        if (donanteId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                entityManager.find(
                        Donante.class,
                        donanteId
                )
        );
    }

    public boolean existePorId(
            UUID donanteId
    ) {

        if (donanteId == null) {
            return false;
        }

        return entityManager.find(
                Donante.class,
                donanteId
        ) != null;
    }
}