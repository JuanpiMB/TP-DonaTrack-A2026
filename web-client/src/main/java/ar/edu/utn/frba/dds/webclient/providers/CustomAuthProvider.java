package ar.edu.utn.frba.dds.webclient.providers;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.auth.AutenticacionApiService;
import ar.edu.utn.frba.dds.webclient.services.auth.SesionService;
import ar.edu.utn.frba.dds.webclient.utils.JwtClaimsReader;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class CustomAuthProvider implements AuthenticationProvider {

  private final AutenticacionApiService autenticacionApiService;
  private final SesionService sesionService;
  private final JwtClaimsReader jwtClaimsReader;

  @Override
  public Authentication authenticate(Authentication authentication) {
    String correo = authentication.getName();
    String clave = String.valueOf(authentication.getCredentials());

    TokensDTO tokens;
    try {
      tokens = autenticacionApiService.ingresar(correo, clave);
    } catch (ServicioException e) {
      if (e.getCause() instanceof WebClientResponseException respuesta
          && respuesta.getStatusCode().is4xxClientError()) {
        throw new BadCredentialsException("El correo o la clave no coinciden", e);
      }
      throw new AuthenticationServiceException("El servicio de autenticación no responde", e);
    }
    if ("CHOFER".equals(jwtClaimsReader.leerClaims(tokens.getAccessToken())
        .get(JwtClaimsReader.CLAIM_ROL, String.class))) {
      throw new BadCredentialsException("El correo o la clave no coinciden");
    }

    return sesionService.abrir(tokens, correo, SesionService.PROVEEDOR_LOCAL);
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }
}
