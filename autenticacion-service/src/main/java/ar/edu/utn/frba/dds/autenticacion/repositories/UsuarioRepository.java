package ar.edu.utn.frba.dds.autenticacion.repositories;

import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

  Optional<Usuario> findByCorreo(String correo);
}
