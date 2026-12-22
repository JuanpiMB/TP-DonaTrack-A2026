package ar.edu.utn.frba.dds.autenticacion.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CuentaChoferRequest {
  @NotBlank
  @Email
  private String correo;
  @NotBlank
  private String nombre;
  @NotNull
  private UUID idCamion;
}
