package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Proveedor;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import ar.edu.utn.frba.dds.autenticacion.responses.TokensResponse;
import ar.edu.utn.frba.dds.autenticacion.utils.JwtUtil;
import ar.edu.utn.frba.dds.autenticacion.utils.VerificadorGoogle;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LoginService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

  public TokensResponse ingresar(String correo, String clave) {
    Usuario usuario = usuarioRepository.findByCorreo(Usuario.normalizarCorreo(correo))
        .filter(encontrado -> encontrado.getProveedor() == Proveedor.LOCAL)
        .filter(encontrado -> passwordEncoder.matches(clave, encontrado.getClave()))
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.UNAUTHORIZED, "El correo o la clave no coinciden"));

    return new TokensResponse(
        jwtUtil.generarAccessToken(usuario), jwtUtil.generarRefreshToken(usuario));
  }

  public TokensResponse ingresarConGoogle(VerificadorGoogle.Identidad identidad) {
    Usuario usuario = usuarioRepository
        .findByProveedorAndIdExterno(Proveedor.GOOGLE, identidad.sub())
        .orElseThrow(() -> sinCuentaDeGoogle(identidad));

    return new TokensResponse(
        jwtUtil.generarAccessToken(usuario), jwtUtil.generarRefreshToken(usuario));
  }

  public TokensResponse refrescar(String refreshToken) {
    Usuario usuario = correoDelRefresh(refreshToken)
        .flatMap(usuarioRepository::findByCorreo)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.UNAUTHORIZED, "El refresh token no es válido"));

    return new TokensResponse(jwtUtil.generarAccessToken(usuario), refreshToken);
  }

  private ResponseStatusException sinCuentaDeGoogle(VerificadorGoogle.Identidad identidad) {
    if (usuarioRepository.findByCorreo(Usuario.normalizarCorreo(identidad.correo())).isPresent()) {
      return new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
    }
    return new ResponseStatusException(
        HttpStatus.NOT_FOUND, "No hay una cuenta para esa identidad de Google");
  }

  private Optional<String> correoDelRefresh(String refreshToken) {
    try {
      Claims claims = jwtUtil.parsearClaims(refreshToken);
      if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
        return Optional.empty();
      }
      return Optional.ofNullable(claims.getSubject());
    } catch (JwtException | IllegalArgumentException e) {
      return Optional.empty();
    }
  }
}
