package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import lombok.Data;

@Data
public class CambioClaveForm {
  private String claveActual;
  private String claveNueva;
  private String claveRepetida;
}
