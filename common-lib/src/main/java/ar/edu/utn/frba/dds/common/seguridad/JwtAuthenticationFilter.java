
package ar.edu.utn.frba.dds.common.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_TIPO_DONANTE = "tipoDonante";
  public static final String CLAIM_ID_DOMINIO = "idDominio";
  public static final String CLAIM_TYPE = "type";
  public static final String TYPE_REFRESH = "refresh";

  private final Key clave;

  public JwtAuthenticationFilter(String secreto) {
    this.clave = Keys.hmacShaKeyFor(
            secreto.getBytes(StandardCharsets.UTF_8)
    );
  }

  @Override
  protected void doFilterInternal(
          HttpServletRequest request,
          HttpServletResponse response,
          FilterChain filterChain
  ) throws ServletException, IOException {

    String header = request.getHeader("Authorization");

    if (header != null && header.startsWith("Bearer ")) {

      try {

        // VALIDAR LA FIRMA Y LEER EL JWT

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(clave)
                .build()
                .parseClaimsJws(header.substring(7))
                .getBody();

        // NO PERMITIR REFRESH TOKENS

        if (TYPE_REFRESH.equals(claims.get(CLAIM_TYPE))) {

          response.sendError(
                  HttpServletResponse.SC_UNAUTHORIZED,
                  "Token inválido"
          );

          return;
        }

        // CREAR LA AUTENTICACIÓN DE SPRING SECURITY

        UsernamePasswordAuthenticationToken autenticacion =
                UsernamePasswordAuthenticationToken.authenticated(
                        claims.getSubject(),
                        null,
                        construirAutoridades(claims)
                );

        // NUEVO:
        // Guardar el ID de dominio del JWT validado
        // dentro de los detalles de autenticación.

        String idDominio = claims.get(
                CLAIM_ID_DOMINIO,
                String.class
        );

        autenticacion.setDetails(idDominio);

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacion);

      } catch (Exception e) {

        response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Token inválido"
        );

        return;
      }
    }

    filterChain.doFilter(request, response);
  }

  private static List<GrantedAuthority> construirAutoridades(
          Claims claims
  ) {

    List<GrantedAuthority> autoridades =
            new ArrayList<>();

    String rol = claims.get(
            CLAIM_ROL,
            String.class
    );

    if (rol != null) {

      autoridades.add(
              new SimpleGrantedAuthority("ROLE_" + rol)
      );
    }

    if ("HUMANO".equals(
            claims.get(CLAIM_TIPO_DONANTE, String.class)
    )) {

      autoridades.add(
              new SimpleGrantedAuthority("DONANTE_HUMANO")
      );
    }

    return autoridades;
  }
}
