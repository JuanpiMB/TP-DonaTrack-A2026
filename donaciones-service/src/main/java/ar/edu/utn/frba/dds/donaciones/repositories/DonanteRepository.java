package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonanteRepository extends JpaRepository<Donante, UUID> {

  @Query("""
      SELECT d FROM Donante d JOIN d.perfilDeContacto.contactos c
      WHERE c.tipo = :tipo AND LOWER(c.contacto) = LOWER(:email)
      """)
  Optional<Donante> findByEmail(@Param("email") String email, @Param("tipo") TipoContacto tipo);

  @Query("""
      SELECT d FROM Donante d
      ORDER BY COALESCE(d.nombre, d.razonSocial), d.id
      """)
  Page<Donante> listarPorNombre(Pageable pagina);

  @Query("""
      SELECT d FROM Donante d
      WHERE LOWER(d.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
         OR LOWER(d.razonSocial) LIKE LOWER(CONCAT('%', :texto, '%'))
         OR (:digitos IS NOT NULL AND EXISTS (
               SELECT 1 FROM Donante o JOIN o.documentos documento
               WHERE o = d
                 AND REPLACE(REPLACE(REPLACE(documento.numero, '-', ''), '.', ''), ' ', '')
                     LIKE CONCAT('%', :digitos, '%')))
      ORDER BY COALESCE(d.nombre, d.razonSocial), d.id
      """)
  Page<Donante> buscarPorNombreODocumento(@Param("texto") String texto,
                                          @Param("digitos") String digitos,
                                          Pageable pagina);

  @Query("""
      SELECT d FROM Donante d
      WHERE d.id IN :ids
      ORDER BY COALESCE(d.nombre, d.razonSocial), d.id
      """)
  Page<Donante> buscarPorIds(@Param("ids") Collection<UUID> ids, Pageable pagina);

  // Importados antes de que las cuentas vivieran en autenticacion-service
  List<Donante> findByUsuarioIsNotNull();
}
