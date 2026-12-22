package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Proveedor;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ClaveService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;

  public void cambiar(String correo, String claveActual, String claveNueva) {
    Usuario usuario = usuarioRepository.findByCorreo(correo)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "La cuenta no existe"));
    if (usuario.getProveedor() != Proveedor.LOCAL) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ingresa con Google");
    }
    if (!passwordEncoder.matches(claveActual, usuario.getClave())) {
      throw new ResponseStatusException(
          HttpStatus.UNPROCESSABLE_ENTITY, "La clave actual no coincide");
    }
    if (claveNueva.equals(claveActual)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "La clave nueva tiene que ser distinta de la actual");
    }

    usuario.setClave(passwordEncoder.encode(claveNueva));
    usuario.setDebeCambiarClave(false);
    usuarioRepository.save(usuario);
  }
}
