package ar.edu.utn.frba.dds.autenticacion.services;

import ar.edu.utn.frba.dds.autenticacion.domain.Proveedor;
import ar.edu.utn.frba.dds.autenticacion.domain.TokenRecuperacionClave;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.events.EnlaceRecuperacionGenerado;
import ar.edu.utn.frba.dds.autenticacion.events.RecuperacionCuentaGoogle;
import ar.edu.utn.frba.dds.autenticacion.repositories.TokenRecuperacionClaveRepository;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RecuperacionClaveService {

  static final Duration ESPERA_ENTRE_PEDIDOS = Duration.ofMinutes(1);

  private static final SecureRandom RANDOM = new SecureRandom();
  private static final int BYTES_TOKEN = 32;

  private final UsuarioRepository usuarioRepository;
  private final TokenRecuperacionClaveRepository tokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final ApplicationEventPublisher eventos;
  private final Duration duracionEnlace;
  private final String urlRestablecer;

  public RecuperacionClaveService(UsuarioRepository usuarioRepository,
                                  TokenRecuperacionClaveRepository tokenRepository,
                                  PasswordEncoder passwordEncoder,
                                  ApplicationEventPublisher eventos,
                                  @Value("${recuperacion.duracion-enlace}") Duration duracionEnlace,
                                  @Value("${recuperacion.url-restablecer}") String urlRestablecer) {
    this.usuarioRepository = usuarioRepository;
    this.tokenRepository = tokenRepository;
    this.passwordEncoder = passwordEncoder;
    this.eventos = eventos;
    this.duracionEnlace = duracionEnlace;
    this.urlRestablecer = urlRestablecer;
  }

  @Transactional
  public void solicitar(String correo) {
    Optional<Usuario> cuenta = usuarioRepository.findByCorreo(Usuario.normalizarCorreo(correo));
    if (cuenta.isEmpty()) {
      return;
    }
    Usuario usuario = cuenta.get();
    if (usuario.getProveedor() != Proveedor.LOCAL) {
      eventos.publishEvent(new RecuperacionCuentaGoogle(
          usuario.getId(), usuario.getNombre(), usuario.getCorreo()));
      return;
    }

    LocalDateTime ahora = LocalDateTime.now();
    boolean pidioHacePoco = tokenRepository.findFirstByUsuarioOrderByCreadoEnDesc(usuario)
        .map(ultimo -> ultimo.getCreadoEn().isAfter(ahora.minus(ESPERA_ENTRE_PEDIDOS)))
        .orElse(false);
    if (pidioHacePoco) {
      return;
    }

    tokenRepository.cerrarPendientes(usuario, ahora);
    String token = generarToken();
    tokenRepository.save(new TokenRecuperacionClave(
        usuario, hashDe(token), ahora, ahora.plus(duracionEnlace)));
    eventos.publishEvent(new EnlaceRecuperacionGenerado(
        usuario.getId(), usuario.getNombre(), usuario.getCorreo(),
        urlRestablecer + "?token=" + token, duracionEnlace.toMinutes()));
  }

  @Transactional
  public void restablecer(String token, String claveNueva) {
    LocalDateTime ahora = LocalDateTime.now();
    TokenRecuperacionClave recuperacion = tokenRepository.findByHash(hashDe(token))
        .filter(encontrado -> encontrado.vigente(ahora))
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.GONE, "El enlace no es válido o ya venció"));

    Usuario usuario = recuperacion.getUsuario();
    usuario.setClave(passwordEncoder.encode(claveNueva));
    usuario.setDebeCambiarClave(false);
    usuarioRepository.save(usuario);

    recuperacion.usar(ahora);
    tokenRepository.save(recuperacion);
  }

  static String generarToken() {
    byte[] bytes = new byte[BYTES_TOKEN];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  static String hashDe(String token) {
    try {
      byte[] hash = MessageDigest.getInstance("SHA-256")
          .digest(token.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("La JVM no tiene SHA-256", e);
    }
  }
}
