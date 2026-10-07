package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntidadNuevaDTO {
  private String razonSocial;
  private String direccion;
}
