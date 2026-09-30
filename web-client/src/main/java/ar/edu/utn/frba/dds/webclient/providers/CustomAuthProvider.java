package ar.edu.utn.frba.dds.webclient.providers;

import ar.edu.utn.frba.dds.webclient.dto.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.AutenticacionApiService;
import ar.edu.utn.frba.dds.webclient.utils.JwtClaimsReader;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class CustomAuthProvider implements AuthenticationProvider {

  private final AutenticacionApiService autenticacionApiService;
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

    Claims claims = jwtClaimsReader.leerClaims(tokens.getAccessToken());
    String nombre = claims.get(JwtClaimsReader.CLAIM_NOMBRE, String.class);
    String rol = claims.get(JwtClaimsReader.CLAIM_ROL, String.class);
    String tipoDonante = claims.get(JwtClaimsReader.CLAIM_TIPO_DONANTE, String.class);

    HttpSession sesion = sesionActual();
    sesion.setAttribute("accessToken", tokens.getAccessToken());
    sesion.setAttribute("refreshToken", tokens.getRefreshToken());
    sesion.setAttribute("correo", correo);
    sesion.setAttribute("nombre", nombre);
    sesion.setAttribute("iniciales", iniciales(nombre));
    sesion.setAttribute("rol", rol);
    sesion.setAttribute("tipoDonante", tipoDonante);
    sesion.setAttribute("idDominio", claims.get(JwtClaimsReader.CLAIM_ID_DOMINIO, String.class));

    List<GrantedAuthority> autoridades = new ArrayList<>();
    autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol));
    if ("HUMANO".equals(tipoDonante)) {
      autoridades.add(new SimpleGrantedAuthority("DONANTE_HUMANO"));
    }
    return UsernamePasswordAuthenticationToken.authenticated(correo, null, autoridades);
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }

  private static HttpSession sesionActual() {
    ServletRequestAttributes atributos =
        (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    return atributos.getRequest().getSession();
  }

  private static String iniciales(String nombre) {
    return Arrays.stream(nombre.trim().split("\\s+"))
        .limit(2)
        .map(palabra -> palabra.substring(0, 1).toUpperCase())
        .collect(Collectors.joining());
  }
}
