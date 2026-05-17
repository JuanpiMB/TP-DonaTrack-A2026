package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;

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
