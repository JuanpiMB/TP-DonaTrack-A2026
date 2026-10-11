package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonanteRepository extends JpaRepository<Donante, UUID> {

  @Query("""
      SELECT d FROM Donante d JOIN d.perfilDeContacto.contactos c
      WHERE c.tipo = :tipo AND LOWER(c.contacto) = LOWER(:email)
      """)
  Optional<Donante> findByEmail(@Param("email") String email, @Param("tipo") TipoContacto tipo);

  // Importados antes de que las cuentas vivieran en autenticacion-service
  List<Donante> findByUsuarioIsNotNull();
}
