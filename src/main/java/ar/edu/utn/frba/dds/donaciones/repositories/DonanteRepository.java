package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import io.micrometer.common.lang.NonNull;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class DonanteRepository {

  @NonNull
  private List<Donante> donantes = new ArrayList<>();

  public List<Donante> obtenerDonantes() {
    return donantes;
  }

  public Donante buscarDonantePorId(Long id) {
    return donantes.stream()
        .filter(d -> id.equals(d.getId()))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El donante no fue encontrado"));
  }

  public Donante guardarDonante(Donante donante) {
    donantes.add(donante);
    return donante;
  }

  public Donante modificarDonante(Donante donante){
    Donante donanteAModificar = buscarDonantePorId(donante.getId());
    donantes.remove(donanteAModificar);
    donantes.add(donante);
    return donante;
  }

  public Donante eliminarDonante(Long id) {
    Donante donante = buscarDonantePorId(id);
    donantes.remove(donante);
    return donante;
  }

}
