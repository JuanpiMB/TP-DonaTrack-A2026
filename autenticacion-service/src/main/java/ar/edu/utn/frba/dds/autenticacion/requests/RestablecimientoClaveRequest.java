package ar.edu.utn.frba.dds.autenticacion.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RestablecimientoClaveRequest {

  @NotBlank
  private String token;

  @NotBlank
  @Size(min = 8)
  private String claveNueva;
}
