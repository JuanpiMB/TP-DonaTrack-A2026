package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;

public class DonanteHumano extends Donante {

  private Persona datosPersonales;
  private PerfilDeContacto contacto;

  public DonanteHumano(Persona datosPersonales, PerfilDeContacto contacto) {
    this.datosPersonales = datosPersonales;
    this.contacto = contacto;
  }
}
