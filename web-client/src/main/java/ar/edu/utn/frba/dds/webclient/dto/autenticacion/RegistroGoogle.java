package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import java.io.Serializable;

public record RegistroGoogle(String idToken, String correo, String nombre, String apellido)
    implements Serializable {

  public static final String EN_SESION = "registroGoogle";
}
