package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NecesidadRepository extends JpaRepository<Necesidad, UUID> {

  @Query("SELECT n FROM Necesidad n WHERE n.entidad.id_entidad_beneficiaria = :idEntidad")
  List<Necesidad> buscarPorEntidad(@Param("idEntidad") UUID idEntidad);
}
