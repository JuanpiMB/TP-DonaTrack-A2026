package ar.edu.utn.frba.dds.autenticacion.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class IngresoGoogleRequest {

  @NotBlank
  private String idToken;
}
