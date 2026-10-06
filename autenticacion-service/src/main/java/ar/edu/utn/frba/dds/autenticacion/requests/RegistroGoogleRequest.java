package ar.edu.utn.frba.dds.autenticacion.requests;

import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.TipoDonante;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistroGoogleRequest {

  @NotBlank
  private String idToken;

  @NotBlank
  private String nombre;

  @NotNull
  private Rol rol;

  private TipoDonante tipoDonante;
}
