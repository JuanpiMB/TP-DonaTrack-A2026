package ar.edu.utn.frba.dds.notificaciones.repositories;

import ar.edu.utn.frba.dds.notificaciones.domain.enums.EstadoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.domain.notificacion.Notificacion;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Transactional
@Repository
public interface NotificacionesRepository extends JpaRepository<Notificacion, UUID> {
    List<Notificacion> findByEstado (EstadoNotificacion estado);
    List<Notificacion> findByClaveEvento(String claveEvento);

    List<Notificacion> findByDestinatario_Id(UUID destinatarioId);
}

//Probablemente sea necesario desarrollar findByEstado en el service y lo mismo con findByClaveEvento, pero tampoco
//creo que sean tan necesarias, por eso no lo hice.