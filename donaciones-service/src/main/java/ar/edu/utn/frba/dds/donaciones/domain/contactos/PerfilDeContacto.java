package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED) // solo para JPA/Hibernate
public class PerfilDeContacto {

  @ElementCollection
  @CollectionTable(
          name = "perfil_contacto",
          joinColumns = @JoinColumn(name = "representante_id")
  )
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

  public void eliminarMedioDeContacto(Contacto medioDeContacto) {
    if (medioDeContacto.equals(contactoPredeterminado)) {
      throw new IllegalStateException("No podés eliminar el contacto predeterminado");
    }
    contactos.remove(medioDeContacto);
  }
}
