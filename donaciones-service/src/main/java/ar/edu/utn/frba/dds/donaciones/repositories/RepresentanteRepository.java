package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface RepresentanteRepository extends JpaRepository<Representante, UUID> {
    @Query("SELECT entidad FROM EntidadBeneficiaria entidad WHERE entidad.id_entidad_beneficiaria = :idEntidad")
    EntidadBeneficiaria buscarPorEntidad(@Param("idEntidad") UUID idEntidad);
}
