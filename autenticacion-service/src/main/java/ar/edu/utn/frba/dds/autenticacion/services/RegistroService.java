package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Proveedor;
import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.TipoDonante;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import ar.edu.utn.frba.dds.autenticacion.requests.CuentaDonanteRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RegistroRequest;
import ar.edu.utn.frba.dds.autenticacion.responses.CuentaCreadaResponse;
import ar.edu.utn.frba.dds.autenticacion.responses.TokensResponse;
import ar.edu.utn.frba.dds.autenticacion.utils.JwtUtil;
import ar.edu.utn.frba.dds.autenticacion.utils.VerificadorGoogle;
import java.security.SecureRandom;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RegistroService {

  // Sin caracteres que se confunden al leerlos en un correo (0/O, 1/l/I)
  private static final String ALFABETO_CLAVE =
      "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
  private static final int LONGITUD_CLAVE_TEMPORAL = 10;
  private static final SecureRandom RANDOM = new SecureRandom();

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

  public TokensResponse registrar(RegistroRequest request) {
    validarRol(request.getRol(), request.getTipoDonante());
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

  public TokensResponse registrarConGoogle(VerificadorGoogle.Identidad identidad, String nombre,
                                           Rol rol, TipoDonante tipoDonante) {
    validarRol(rol, tipoDonante);
    String correo = Usuario.normalizarCorreo(identidad.correo());
    if (usuarioRepository.findByCorreo(correo).isPresent()
        || usuarioRepository.findByProveedorAndIdExterno(Proveedor.GOOGLE, identidad.sub())
        .isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
    }

    Usuario usuario = new Usuario();
    usuario.setCorreo(correo);
    usuario.setNombre(nombre);
    usuario.setRol(rol);
    usuario.setTipoDonante(tipoDonante);
    usuario.setProveedor(Proveedor.GOOGLE);
    usuario.setIdExterno(identidad.sub());
    usuarioRepository.save(usuario);

    return new TokensResponse(
        jwtUtil.generarAccessToken(usuario), jwtUtil.generarRefreshToken(usuario));
  }

  // Cuenta que da de alta el administrador (formulario o CSV): nace vinculada al donante
  // y con una clave temporal que el servicio de donaciones le manda por correo
  public CuentaCreadaResponse crearCuentaDonante(CuentaDonanteRequest request) {
    String correo = Usuario.normalizarCorreo(request.getCorreo());
    if (usuarioRepository.findByCorreo(correo).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
    }

    String claveTemporal = generarClaveTemporal();
    Usuario usuario = new Usuario();
    usuario.setCorreo(correo);
    usuario.setClave(passwordEncoder.encode(claveTemporal));
    usuario.setNombre(request.getNombre());
    usuario.setRol(Rol.DONANTE);
    usuario.setTipoDonante(request.getTipoDonante());
    usuario.setIdDominio(request.getIdDominio());
    usuario.setDebeCambiarClave(true);
    usuarioRepository.save(usuario);

    return new CuentaCreadaResponse(usuario.getId(), claveTemporal);
  }

  public void vincularDominio(String correo, UUID idDominio) {
    Usuario usuario = cuentaSinDominio(correo);
    if (usuarioRepository.existsByIdDominio(idDominio)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          "Ese registro ya está vinculado a otra cuenta");
    }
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

  static String generarClaveTemporal() {
    StringBuilder clave = new StringBuilder(LONGITUD_CLAVE_TEMPORAL);
    for (int i = 0; i < LONGITUD_CLAVE_TEMPORAL; i++) {
      clave.append(ALFABETO_CLAVE.charAt(RANDOM.nextInt(ALFABETO_CLAVE.length())));
    }
    return clave.toString();
  }

  private static void validarRol(Rol rol, TipoDonante tipoDonante) {
    if (rol != Rol.DONANTE && rol != Rol.ENTIDAD) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Solo se pueden registrar donantes y entidades");
    }
    if (rol == Rol.DONANTE && tipoDonante == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El tipo de donante es obligatorio");
    }
    if (rol == Rol.ENTIDAD && tipoDonante != null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Una entidad no lleva tipo de donante");
    }
  }
}
