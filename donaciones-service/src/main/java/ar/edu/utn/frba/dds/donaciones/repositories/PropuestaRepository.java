package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;


@Repository
public interface PropuestaRepository extends JpaRepository <PropuestaAsignacion, UUID> {
  @Query("SELECT propuesta FROM PropuestaAsignacion propuesta WHERE propuesta.id_propuesta = :idPropuesta")
  PropuestaAsignacion encontrarPropuestaPorId(@Param("idPropuesta") UUID idPropuesta);

  @Query("SELECT propuesta FROM PropuestaAsignacion propuesta WHERE propuesta.donacion.id_donacion_resultante = :idDonacionResultante")
  List<PropuestaAsignacion> findByIdDonacionResultante(@Param("idDonacionResultante") UUID idDonacionResultante);

}
