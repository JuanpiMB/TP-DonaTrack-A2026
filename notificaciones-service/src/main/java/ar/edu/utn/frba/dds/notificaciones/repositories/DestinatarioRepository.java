package ar.edu.utn.frba.dds.notificaciones.repositories;

import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DestinatarioRepository extends JpaRepository<Destinatario, UUID> {
}
