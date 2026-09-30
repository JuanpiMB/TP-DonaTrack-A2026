package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import ar.edu.utn.frba.dds.autenticacion.requests.RegistroRequest;
import ar.edu.utn.frba.dds.autenticacion.responses.TokensResponse;
import ar.edu.utn.frba.dds.autenticacion.utils.JwtUtil;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RegistroService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

  public TokensResponse registrar(RegistroRequest request) {
    validarRol(request);
    String correo = Usuario.normalizarCorreo(request.getCorreo());
    if (usuarioRepository.findByCorreo(correo).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
    }

    Usuario usuario = new Usuario();
    usuario.setCorreo(correo);
    usuario.setClave(passwordEncoder.encode(request.getClave()));
    usuario.setNombre(request.getNombre());
    usuario.setRol(request.getRol());
    usuario.setTipoDonante(request.getTipoDonante());
    usuarioRepository.save(usuario);

    return new TokensResponse(
        jwtUtil.generarAccessToken(usuario), jwtUtil.generarRefreshToken(usuario));
  }

  public void vincularDominio(String correo, UUID idDominio) {
    Usuario usuario = cuentaSinDominio(correo);
    usuario.setIdDominio(idDominio);
    usuarioRepository.save(usuario);
  }

  public void borrarCuenta(String correo) {
    usuarioRepository.delete(cuentaSinDominio(correo));
  }

  private Usuario cuentaSinDominio(String correo) {
    Usuario usuario = usuarioRepository.findByCorreo(correo)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "La cuenta no existe"));
    if (usuario.getIdDominio() != null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya está vinculada");
    }
    return usuario;
  }

  private static void validarRol(RegistroRequest request) {
    if (request.getRol() == Rol.ADMIN) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "No se puede registrar una cuenta de administración");
    }
    if (request.getRol() == Rol.DONANTE && request.getTipoDonante() == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El tipo de donante es obligatorio");
    }
    if (request.getRol() == Rol.ENTIDAD && request.getTipoDonante() != null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Una entidad no lleva tipo de donante");
    }
  }
}
