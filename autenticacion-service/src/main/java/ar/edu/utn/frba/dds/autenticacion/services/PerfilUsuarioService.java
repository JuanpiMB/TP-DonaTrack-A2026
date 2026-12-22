package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PerfilUsuarioService {

  private final UsuarioRepository usuarioRepository;

  public void cambiarNombre(String correo, String nombre) {
    Usuario usuario = usuarioRepository.findByCorreo(correo)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "La cuenta no existe"));
    usuario.setNombre(nombre.trim());
    usuarioRepository.save(usuario);
  }
}
