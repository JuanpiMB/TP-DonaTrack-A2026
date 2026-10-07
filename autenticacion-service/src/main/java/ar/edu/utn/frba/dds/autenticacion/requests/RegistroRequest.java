package ar.edu.utn.frba.dds.autenticacion.requests;

import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.TipoDonante;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistroRequest {

  @NotBlank
  @Email
  private String correo;

  @NotBlank
  @Size(min = 8)
  private String clave;

  @NotBlank
  private String nombre;

  @NotNull
  private Rol rol;

  private TipoDonante tipoDonante;
}
