package ar.edu.utn.frba.dds.donaciones.models.entities.contactos;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Mail implements MedioDeContacto {

  private String direccionDeCorreo;

  //----------------------------- METODOS ------------------------------

  @Override
  public void notificar(String mensaje) {
    //TODO
  }

}
