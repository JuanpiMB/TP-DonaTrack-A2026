package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import io.micrometer.common.lang.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Repository
public class DonanteRepository {

  @NonNull private List<Donante> donantes = new ArrayList<>(List.of(
          new Donante(
                  "Maximiliano Salas",
                  new PerfilDeContacto(List.of(
                            new Contacto("fernandocab912@gmail.com", TipoContacto.EMAIL),
                            new Contacto("+5491124943277", TipoContacto.WHATSAPP),
                            new Contacto("+541124943277", TipoContacto.SMS)
                          ),
                          new Contacto("+541124943277", TipoContacto.SMS)
                  ),
                  31L
            ))
          );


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
