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
  private PerfilDeContacto perfilDeContacto;

  public DonanteJuridico(String razonSocial, Organizacion tipo, String rubro, PerfilDeContacto perfilDeContacto){
    this.razonSocial = razonSocial;
    this.tipo = tipo;
    this.rubro = rubro;
    this.representantes =  new ArrayList<>();
    this.perfilDeContacto = perfilDeContacto;
  }

  public void añadirRepresentante(Persona representante){
    this.representantes.add(representante);
  }

  public String getRazonSocial() {
    return razonSocial;
  }

}
