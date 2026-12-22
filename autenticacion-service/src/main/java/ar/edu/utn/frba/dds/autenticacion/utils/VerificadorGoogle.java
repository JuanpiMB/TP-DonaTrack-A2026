package ar.edu.utn.frba.dds.autenticacion.utils;

import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class VerificadorGoogle {

  private final JwtDecoder decodificador;

  public VerificadorGoogle(@Value("${google.client-id}") String clientId,
                           @Value("${google.jwk-set-uri}") String jwkSetUri,
                           @Value("${google.emisores}") List<String> emisores) {
    NimbusJwtDecoder decodificador = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
    decodificador.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
        new JwtTimestampValidator(),
        new JwtClaimValidator<Object>(JwtClaimNames.ISS,
            emisor -> emisores.contains(String.valueOf(emisor))),
        new JwtClaimValidator<Object>(JwtClaimNames.AUD,
            audiencia -> audiencia instanceof Collection<?> lista && lista.contains(clientId)),
        new JwtClaimValidator<Object>("email",
            correo -> correo instanceof String texto && !texto.isBlank()),
        new JwtClaimValidator<Object>("email_verified",
            verificado -> Boolean.TRUE.equals(verificado) || "true".equals(verificado))));
    this.decodificador = decodificador;
  }

  public Identidad verificar(String idToken) {
    Jwt jwt;
    try {
      jwt = decodificador.decode(idToken);
    } catch (BadJwtException e) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El token de Google no es válido");
    } catch (JwtException e) {
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "No se pudo verificar el token con Google");
    }
    return new Identidad(jwt.getSubject(), jwt.getClaimAsString("email"));
  }

  public record Identidad(String sub, String correo) {
  }
}
