package ar.edu.utn.frba.dds.donaciones.models.entities.contactos;

import java.util.ArrayList;
import java.util.List;

public class PerfilDeContacto {

  private List<MedioDeContacto> contactos = new ArrayList<MedioDeContacto>();
  private MedioDeContacto contactoPredeterminado;

  public PerfilDeContacto(MedioDeContacto contactoPredeterminado, List<MedioDeContacto> contactos) {
    this.contactoPredeterminado = contactoPredeterminado;
    this.contactos = contactos;
  }

  public void agregarMedioDeContacto(MedioDeContacto contacto) {
    contactos.add(contacto);
  }

  public void establecerMedioDeContactoPredeterminado (MedioDeContacto contacto) {
    this.contactoPredeterminado = contacto;
  }

}
