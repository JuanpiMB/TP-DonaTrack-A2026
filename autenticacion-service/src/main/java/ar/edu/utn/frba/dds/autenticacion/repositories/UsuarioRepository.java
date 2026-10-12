package ar.edu.utn.frba.dds.autenticacion.repositories;

import ar.edu.utn.frba.dds.autenticacion.domain.Proveedor;
import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

  Optional<Usuario> findByCorreo(String correo);

  Optional<Usuario> findByProveedorAndIdExterno(Proveedor proveedor, String idExterno);

  boolean existsByIdDominio(UUID idDominio);

  List<Usuario> findByRol(Rol rol);

  List<Usuario> findByRolAndIdDominio(Rol rol, UUID idDominio);
}
