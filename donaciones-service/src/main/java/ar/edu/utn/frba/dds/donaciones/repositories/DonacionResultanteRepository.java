package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DonacionResultanteRepository extends JpaRepository<DonacionResultante, UUID> {

    // Resultantes en el estado dado que no tienen ninguna propuesta en el estado de propuesta dado.
    // Si una propuesta se borra de la base, la resultante vuelve a aparecer acá y se regenera.
    @Query("""
            SELECT r FROM DonacionResultante r
            WHERE r.estado = :estado
              AND NOT EXISTS (
                  SELECT p FROM PropuestaAsignacion p
                  WHERE p.donacion = r AND p.estado = :estadoPropuesta
              )
            """)
    List<DonacionResultante> buscarSinPropuesta(
            @Param("estado") EstadoDonacion estado,
            @Param("estadoPropuesta") EstadoPropuesta estadoPropuesta
    );
}
