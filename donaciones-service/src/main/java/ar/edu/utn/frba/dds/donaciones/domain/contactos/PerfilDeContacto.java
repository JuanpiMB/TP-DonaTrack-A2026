package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
public class PerfilDeContacto {

  @NonNull private List<Contacto> contactos;
  @NonNull private Contacto contactoPredeterminado;


  //----------------------------- METODOS ------------------------------

  public void agregarContacto(Contacto medioDeContacto){
    contactos.add(medioDeContacto);
  }

  public void eliminarMedioDeContacto(Contacto medioDeContacto){
    contactos.remove(medioDeContacto);
  }


}
