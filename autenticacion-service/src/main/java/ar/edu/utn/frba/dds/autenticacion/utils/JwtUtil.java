package ar.edu.utn.frba.dds.autenticacion.utils;

import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

  public static final String CLAIM_NOMBRE = "nombre";
  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_TIPO_DONANTE = "tipoDonante";
  public static final String CLAIM_ID_DOMINIO = "idDominio";
  public static final String CLAIM_DEBE_CAMBIAR_CLAVE = "debeCambiarClave";
  public static final String CLAIM_TYPE = "type";
  public static final String TYPE_REFRESH = "refresh";

  private static final String EMISOR = "autenticacion-service";

  private final Key clave;
  private final Duration duracionAccess;
  private final Duration duracionRefresh;

  public JwtUtil(@Value("${jwt.secret}") String secreto,
                 @Value("${jwt.duracion-access:15m}") Duration duracionAccess,
                 @Value("${jwt.duracion-refresh:7d}") Duration duracionRefresh) {
    this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    this.duracionAccess = duracionAccess;
    this.duracionRefresh = duracionRefresh;
  }

  public String generarAccessToken(Usuario usuario) {
    Instant ahora = Instant.now();
    JwtBuilder token = Jwts.builder()
        .setSubject(usuario.getCorreo())
        .setIssuer(EMISOR)
        .claim(CLAIM_NOMBRE, usuario.getNombre())
        .claim(CLAIM_ROL, usuario.getRol().name())
        .setIssuedAt(Date.from(ahora))
        .setExpiration(Date.from(ahora.plus(duracionAccess)));

    if (usuario.getTipoDonante() != null) {
      token.claim(CLAIM_TIPO_DONANTE, usuario.getTipoDonante().name());
    }
    if (usuario.getIdDominio() != null) {
      token.claim(CLAIM_ID_DOMINIO, usuario.getIdDominio().toString());
    }
    if (usuario.isDebeCambiarClave()) {
      token.claim(CLAIM_DEBE_CAMBIAR_CLAVE, true);
    }

    return token.signWith(clave, SignatureAlgorithm.HS256).compact();
  }

  public String generarRefreshToken(Usuario usuario) {
    Instant ahora = Instant.now();
    return Jwts.builder()
        .setSubject(usuario.getCorreo())
        .setIssuer(EMISOR)
        .claim(CLAIM_TYPE, TYPE_REFRESH)
        .setIssuedAt(Date.from(ahora))
        .setExpiration(Date.from(ahora.plus(duracionRefresh)))
        .signWith(clave, SignatureAlgorithm.HS256)
        .compact();
  }

  public Claims parsearClaims(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(clave)
        .build()
        .parseClaimsJws(token)
        .getBody();
  }
}
