package ar.edu.utn.frba.dds.donaciones.models.entities.contactos;

import java.util.ArrayList;
import java.util.List;

public class PerfilDeContacto {

  private List<MedioDeContacto> contactos = new ArrayList<MedioDeContacto>();
  private MedioDeContacto contactoPredeterminado;

  //---------------------- CONSTRUCTOR ------------------------

  public PerfilDeContacto(MedioDeContacto contactoPredeterminado, List<MedioDeContacto> contactos) {
    this.contactoPredeterminado = contactoPredeterminado;
    this.contactos = contactos;
  }

  //--------------------- GETTERS Y SETTERS -----------------------------

  public void setContactoPredeterminado (MedioDeContacto contacto) {
    this.contactoPredeterminado = contacto;
  }

  public MedioDeContacto getContactoPredeterminado(){
    if(this.contactos.size() == 0 || this.contactoPredeterminado == null){
      // En este caso, el service deberia encargarse la lanzar una exception especifica, para mejorar
      // y mantenerlo simple, lanzo una exception en runtime.
      throw new RuntimeException("El metodo de contacto");
    }
    return this.contactoPredeterminado;
  }

  //----------------------------- METODOS ------------------------------

  public void agregarMedioDeContacto(MedioDeContacto contacto) {
    contactos.add(contacto);
  }

}
