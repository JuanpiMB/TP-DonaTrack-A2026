package ar.edu.utn.frba.dds.autenticacion.requests;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VincularDominioRequest {

  @NotNull
  private UUID idDominio;
}
