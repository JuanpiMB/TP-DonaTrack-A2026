package ar.edu.utn.frba.dds.webclient.services.auth;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.utils.JwtClaimsReader;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class SesionService {

  public static final String PROVEEDOR_LOCAL = "LOCAL";
  public static final String PROVEEDOR_GOOGLE = "GOOGLE";
  public static final String DEBE_CAMBIAR_CLAVE = "debeCambiarClave";

  private final JwtClaimsReader jwtClaimsReader;

  public Authentication abrir(TokensDTO tokens, String correo, String proveedor) {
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
    sesion.setAttribute("proveedor", proveedor);
    sesion.setAttribute(DEBE_CAMBIAR_CLAVE, Boolean.TRUE.equals(
        claims.get(JwtClaimsReader.CLAIM_DEBE_CAMBIAR_CLAVE, Boolean.class)));

    List<GrantedAuthority> autoridades = new ArrayList<>();
    autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol));
    if ("HUMANO".equals(tipoDonante)) {
      autoridades.add(new SimpleGrantedAuthority("DONANTE_HUMANO"));
    }
    return UsernamePasswordAuthenticationToken.authenticated(correo, null, autoridades);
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
