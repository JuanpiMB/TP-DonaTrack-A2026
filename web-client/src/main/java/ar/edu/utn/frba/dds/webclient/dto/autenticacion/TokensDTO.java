package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import lombok.Data;

@Data
public class TokensDTO {
  private String accessToken;
  private String refreshToken;
}
