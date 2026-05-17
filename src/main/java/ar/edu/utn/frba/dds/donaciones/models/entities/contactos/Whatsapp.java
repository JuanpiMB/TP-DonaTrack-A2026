package ar.edu.utn.frba.dds.donaciones.models.entities.contactos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Whatsapp implements MedioDeContacto {

  private String numero;

  //----------------------------- METODOS ------------------------------

  @Override
  public void notificar(String mensaje) {
    //TODO
  }

}
