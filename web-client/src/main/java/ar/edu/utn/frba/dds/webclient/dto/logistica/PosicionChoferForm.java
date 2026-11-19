package ar.edu.utn.frba.dds.webclient.dto.logistica;

import lombok.Data;

// Lo que manda el navegador del chofer; la hora la pone el servidor
@Data
public class PosicionChoferForm {
  private Double latitud;
  private Double longitud;
  private Double velocidadKmh;
}
