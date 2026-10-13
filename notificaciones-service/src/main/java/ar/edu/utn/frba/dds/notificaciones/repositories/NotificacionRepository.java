package ar.edu.utn.frba.dds.notificaciones.repositories;

import ar.edu.utn.frba.dds.notificaciones.domain.enums.EstadoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.domain.notificacion.Notificacion;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Transactional
@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, UUID> {

    List<Notificacion> findByEstado(EstadoNotificacion estado);

    List<Notificacion> findByClaveEvento(String claveEvento);

    @Query("""
            SELECT n
            FROM Notificacion n
            WHERE n.destinatario.id_destinatario = :destinatarioId
            ORDER BY n.fechaCreacion DESC
            """)
    List<Notificacion> findByDestinatarioId(
            @Param("destinatarioId") UUID destinatarioId
    );
}