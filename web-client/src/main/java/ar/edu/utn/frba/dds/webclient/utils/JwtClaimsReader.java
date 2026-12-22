package ar.edu.utn.frba.dds.webclient.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtClaimsReader {

  public static final String CLAIM_NOMBRE = "nombre";
  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_TIPO_DONANTE = "tipoDonante";
  public static final String CLAIM_ID_DOMINIO = "idDominio";
  public static final String CLAIM_DEBE_CAMBIAR_CLAVE = "debeCambiarClave";

  private final Key clave;

  public JwtClaimsReader(@Value("${jwt.secret}") String secreto) {
    this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
  }

  public Claims leerClaims(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(clave)
        .build()
        .parseClaimsJws(token)
        .getBody();
  }
}
