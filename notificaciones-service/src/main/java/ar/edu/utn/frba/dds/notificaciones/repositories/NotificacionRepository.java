package ar.edu.utn.frba.dds.notificaciones.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

@Transactional
@Repository
public class NotificacionRepository {
    @PersistenceContext
    private EntityManager entityManager; // interfaz central del ORM, que traduce los objetos a datos

}
