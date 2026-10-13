package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import ar.edu.utn.frba.dds.autenticacion.requests.CuentaChoferRequest;
import ar.edu.utn.frba.dds.autenticacion.responses.ChoferResponse;
import ar.edu.utn.frba.dds.autenticacion.responses.CuentaCreadaResponse;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ChoferService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;

  public CuentaCreadaResponse crear(CuentaChoferRequest request) {
    String correo = Usuario.normalizarCorreo(request.getCorreo());
    if (usuarioRepository.findByCorreo(correo).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
    }

    String claveTemporal = RegistroService.generarClaveTemporal();
    Usuario usuario = new Usuario();
    usuario.setCorreo(correo);
    usuario.setClave(passwordEncoder.encode(claveTemporal));
    usuario.setNombre(request.getNombre());
    usuario.setRol(Rol.CHOFER);
    usuario.setIdDominio(request.getIdCamion());
    usuarioRepository.save(usuario);

    return new CuentaCreadaResponse(usuario.getId(), claveTemporal);
  }

  public List<ChoferResponse> listar(UUID idCamion) {
    List<Usuario> choferes = idCamion == null
        ? usuarioRepository.findByRol(Rol.CHOFER)
        : usuarioRepository.findByRolAndIdDominio(Rol.CHOFER, idCamion);
    return choferes.stream()
        .map(chofer -> new ChoferResponse(
            chofer.getId(), chofer.getCorreo(), chofer.getNombre(), chofer.getIdDominio()))
        .toList();
  }

  public void cambiarCamion(UUID idCuenta, UUID idCamion) {
    Usuario chofer = buscarChofer(idCuenta);
    chofer.setIdDominio(idCamion);
    usuarioRepository.save(chofer);
  }

  public void borrar(UUID idCuenta) {
    usuarioRepository.delete(buscarChofer(idCuenta));
  }

  private Usuario buscarChofer(UUID idCuenta) {
    return usuarioRepository.findById(idCuenta)
        .filter(usuario -> usuario.getRol() == Rol.CHOFER)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "No existe un chofer con esa cuenta"));
  }
}
