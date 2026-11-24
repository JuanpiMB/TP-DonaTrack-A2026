package ar.edu.utn.frba.dds.autenticacion.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CambioNombreRequest {

  @NotBlank
  @Size(max = 150)
  private String nombre;
}
