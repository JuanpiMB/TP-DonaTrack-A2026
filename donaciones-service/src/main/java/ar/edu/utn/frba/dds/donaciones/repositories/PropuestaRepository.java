package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface PropuestaRepository extends JpaRepository <PropuestaAsignacion, UUID> {
  @Query("SELECT propuesta FROM PropuestaAsignacion propuesta WHERE propuesta.id_propuesta = :idPropuesta")
  PropuestaAsignacion encontrarPropuestaPorId(@Param("idPropuesta") UUID idPropuesta);

  @Query("SELECT propuesta FROM PropuestaAsignacion propuesta WHERE propuesta.donacion.id_donacion_resultante = :idDonacionResultante")
  List<PropuestaAsignacion> findByIdDonacionResultante(@Param("idDonacionResultante") UUID idDonacionResultante);

}
