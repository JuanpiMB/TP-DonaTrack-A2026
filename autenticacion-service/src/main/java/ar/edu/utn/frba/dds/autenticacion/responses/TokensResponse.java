package ar.edu.utn.frba.dds.autenticacion.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokensResponse {

  private String accessToken;
  private String refreshToken;
}
