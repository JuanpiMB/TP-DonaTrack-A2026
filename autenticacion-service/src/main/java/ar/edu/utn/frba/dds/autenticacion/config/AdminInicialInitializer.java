package ar.edu.utn.frba.dds.autenticacion.config;

import ar.edu.utn.frba.dds.autenticacion.domain.Rol;
import ar.edu.utn.frba.dds.autenticacion.domain.Usuario;
import ar.edu.utn.frba.dds.autenticacion.repositories.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInicialInitializer implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(AdminInicialInitializer.class);

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final String correo;
  private final String clave;
  private final String nombre;

  public AdminInicialInitializer(UsuarioRepository usuarioRepository,
                                 PasswordEncoder passwordEncoder,
                                 @Value("${admin.correo}") String correo,
                                 @Value("${admin.clave}") String clave,
                                 @Value("${admin.nombre}") String nombre) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
    this.correo = Usuario.normalizarCorreo(correo);
    this.clave = clave;
    this.nombre = nombre;
  }

  @Override
  public void run(String... args) {
    if (usuarioRepository.findByCorreo(correo).isPresent()) {
      return;
    }

    Usuario admin = new Usuario();
    admin.setCorreo(correo);
    admin.setClave(passwordEncoder.encode(clave));
    admin.setNombre(nombre);
    admin.setRol(Rol.ADMIN);
    usuarioRepository.save(admin);

    log.info("Se creó el admin inicial {}", correo);
  }
}
