package ar.edu.utn.frba.dds.webclient.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DestacadaDTO {
  private String foto;
  private String titulo;
  private String entidad;
  private LocalDateTime fechaRecepcion;
}
