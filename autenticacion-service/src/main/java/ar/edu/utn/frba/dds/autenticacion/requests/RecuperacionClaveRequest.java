package ar.edu.utn.frba.dds.autenticacion.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RecuperacionClaveRequest {

  @NotBlank
  @Email
  private String correo;
}
