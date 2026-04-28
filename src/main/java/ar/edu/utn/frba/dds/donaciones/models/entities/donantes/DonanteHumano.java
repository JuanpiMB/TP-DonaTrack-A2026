package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;

public class DonanteHumano extends Donante {

  private Persona datosPersonales;

  public void setDatosPersonales(Persona datosPersonales) {
    this.datosPersonales = datosPersonales;
  }
  
  public DonanteHumano(Persona datosPersonales, PerfilDeContacto contacto){
    super(contacto);
    this.datosPersonales = datosPersonales;
  }

}
