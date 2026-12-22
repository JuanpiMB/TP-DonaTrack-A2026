package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import lombok.Data;

@Data
public class RestablecimientoClaveForm {
  private String token;
  private String claveNueva;
  private String claveRepetida;
}
