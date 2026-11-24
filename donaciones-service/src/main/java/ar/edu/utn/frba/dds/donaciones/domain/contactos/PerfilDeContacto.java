package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Embeddable
@NoArgsConstructor
public class PerfilDeContacto {

  @ElementCollection(fetch = FetchType.EAGER)
  private List<Contacto> contactos = new ArrayList<>();

  @Embedded
  private Contacto contactoPredeterminado;

  public PerfilDeContacto(List<Contacto> contactos, Contacto contactoPredeterminado) {
    if (contactos == null || contactos.isEmpty()) {
      throw new IllegalArgumentException("Debe cargar al menos un contacto");
    }
    if (contactoPredeterminado == null) {
      throw new IllegalArgumentException("Debe indicar un contacto predeterminado");
    }
    if (!contactos.contains(contactoPredeterminado)) {
      throw new IllegalArgumentException("El contacto predeterminado debe estar entre los contactos cargados");
    }
    this.contactos = new ArrayList<>(contactos); // copia defensiva, ver nota abajo
    this.contactoPredeterminado = contactoPredeterminado;
  }

  //----------------------------- METODOS ------------------------------

  public void agregarContacto(Contacto medioDeContacto) {
    contactos.add(medioDeContacto);
  }

  public void reemplazarContacto(TipoContacto tipo, String valor) {
    contactos.removeIf(contacto -> contacto.getTipo() == tipo);
    if (valor != null && !valor.isBlank()) {
      contactos.add(new Contacto(valor.trim(), tipo));
    }
  }

  public void elegirPredeterminado(TipoContacto tipo) {
    this.contactoPredeterminado = contactos.stream()
        .filter(contacto -> contacto.getTipo() == tipo)
        .findFirst()
        .map(contacto -> new Contacto(contacto.getContacto(), contacto.getTipo()))
        .orElseThrow(() -> new IllegalArgumentException(
            "El medio predeterminado tiene que estar entre los contactos cargados"));
  }

  public void eliminarMedioDeContacto(Contacto medioDeContacto) {
    if (medioDeContacto.equals(contactoPredeterminado)) {
      throw new IllegalStateException("No podés eliminar el contacto predeterminado");
    }
    contactos.remove(medioDeContacto);
  }
}
