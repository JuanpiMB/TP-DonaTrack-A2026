package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Data
public class PerfilDeContacto {

  private List<Contacto> contactos;
  private Contacto contactoPredeterminado;


  //----------------------------- METODOS ------------------------------

  public void agregarContacto(Contacto medioDeContacto){
    contactos.add(medioDeContacto);
  }

  public void eliminarMedioDeContacto(Contacto medioDeContacto){
    contactos.remove(medioDeContacto);
  }


}
