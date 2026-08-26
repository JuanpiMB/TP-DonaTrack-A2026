package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

// PENDIENTE: PropuestaAsignacion todavia no es una @Entity (y su id es Long, no UUID),
// asi que este repositorio sigue siendo en memoria. Para persistirlo hay que mapear
// antes PropuestaAsignacion, RankingAlgoritmo y NecesidadPuntuada.
@Repository
public class PropuestaRepository {

  private final List<PropuestaAsignacion> propuestas = new ArrayList<>();
  private final AtomicLong contador = new AtomicLong(1);

  public List<PropuestaAsignacion> obtenerPropuestas() {
    return this.propuestas;
  }

  public PropuestaAsignacion obtenerPropuestaPorId(Long idPropuesta) {
    return this.propuestas.stream()
            .filter(p -> p.getIdPropuesta().equals(idPropuesta))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La propuesta de asignación no fue encontrada"));
  }

  public void añadirPropuestas(List<PropuestaAsignacion> nuevas) {
    nuevas.forEach(p -> p.setIdPropuesta(contador.getAndIncrement()));
    this.propuestas.addAll(nuevas);
  }
}
