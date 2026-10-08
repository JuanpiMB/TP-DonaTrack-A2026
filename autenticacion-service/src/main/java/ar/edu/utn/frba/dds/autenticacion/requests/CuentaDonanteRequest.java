package ar.edu.utn.frba.dds.autenticacion.requests;

import ar.edu.utn.frba.dds.autenticacion.domain.TipoDonante;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CuentaDonanteRequest {

  @NotBlank
  @Email
  private String correo;

  @NotBlank
  private String nombre;

  @NotNull
  private TipoDonante tipoDonante;

  @NotNull
  private UUID idDominio;
}
