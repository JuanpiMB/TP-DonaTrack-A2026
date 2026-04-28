package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.models.entities.enums.Organizacion;
import java.util.ArrayList;
import java.util.List;

public class DonanteJuridico extends Donante {

  private String razonSocial;
  private Organizacion tipo;
  private String rubro;
  private List <Persona> representantes;

  //---------------------- CONSTRUCTOR ------------------------

  public DonanteJuridico(String razonSocial, Organizacion tipo, String rubro, PerfilDeContacto contacto){
    super(contacto);
    this.razonSocial = razonSocial;
    this.tipo = tipo;
    this.rubro = rubro;
    this.representantes =  new ArrayList<>();
  }

  //------------------------------------- GETTERS Y SETTERS ---------------------------

  public String getRazonSocial() {
    return razonSocial;
  }

  //----------------------------- METODOS ------------------------------

  public void añadirRepresentante(Persona representante){
    this.representantes.add(representante);
  }

}
