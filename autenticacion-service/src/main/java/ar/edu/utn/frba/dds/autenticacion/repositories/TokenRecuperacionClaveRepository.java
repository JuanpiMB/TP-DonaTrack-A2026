package ar.edu.utn.frba.dds.autenticacion.repositories;

import ar.edu.utn.frba.dds.autenticacion.domain.TokenRecuperacionClave;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRecuperacionClaveRepository
    extends JpaRepository<TokenRecuperacionClave, UUID> {

  Optional<TokenRecuperacionClave> findByHash(String hash);

  Optional<TokenRecuperacionClave> findFirstByUsuarioOrderByCreadoEnDesc(Usuario usuario);

  @Modifying
  @Query("update TokenRecuperacionClave t set t.usadoEn = :ahora "
      + "where t.usuario = :usuario and t.usadoEn is null")
  int cerrarPendientes(@Param("usuario") Usuario usuario, @Param("ahora") LocalDateTime ahora);
}
