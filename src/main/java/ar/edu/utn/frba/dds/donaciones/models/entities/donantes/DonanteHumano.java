package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;

public class DonanteHumano{

  private Persona datosPersonales;

  //---------------------- CONSTRUCTOR --------------------------------------------------

  public DonanteHumano(Persona datosPersonales, PerfilDeContacto contacto){
    this.datosPersonales = datosPersonales;
  }

  //------------------------------------- GETTERS Y SETTERS -----------------------------

  public void setDatosPersonales(Persona datosPersonales) {
    this.datosPersonales = datosPersonales;
  }

  //----------------------------- METODOS -----------------------------------------------

}
