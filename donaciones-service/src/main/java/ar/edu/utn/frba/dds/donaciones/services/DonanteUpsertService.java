package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Documento;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.domain.usuarios.Usuario;
import ar.edu.utn.frba.dds.donaciones.dto.FilaDonanteCsv;
import ar.edu.utn.frba.dds.donaciones.events.DonanteImportadoEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea o actualiza un único donante a partir de una fila de importación.
 * Vive en un bean propio (separado de {@link ImportacionDonantesService}) para que
 * el @Transactional por fila sea efectivo: si estuviera en el mismo bean que itera
 * el archivo, la auto-invocación evitaría el proxy transaccional de Spring.
 */
@Service
public class DonanteUpsertService {

  private static final String ALFABETO_PASSWORD =
      "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
  private static final int LONGITUD_PASSWORD = 10;
  private static final SecureRandom RANDOM = new SecureRandom();

  private final DonanteRepository donanteRepository;
  private final ApplicationEventPublisher eventPublisher;

  public DonanteUpsertService(
      DonanteRepository donanteRepository,
      ApplicationEventPublisher eventPublisher
  ) {
    this.donanteRepository = donanteRepository;
    this.eventPublisher = eventPublisher;
  }

  /**
   * @return true si se creó un donante nuevo, false si se actualizó uno existente.
   */
  @Transactional
  public boolean upsertDesdeFilaCsv(FilaDonanteCsv fila) {
    return donanteRepository.findByEmail(fila.email(), TipoContacto.EMAIL)
        .map(donante -> {
          actualizarDatos(donante, fila);
          return false;
        })
        .orElseGet(() -> {
          crearDonante(fila);
          return true;
        });
  }

  private void actualizarDatos(Donante donante, FilaDonanteCsv fila) {
    if (donante.getTipo() == TipoDonante.JURIDICO) {
      donante.setRazonSocial(fila.nombreORazonSocial());
    } else {
      donante.setNombre(fila.nombreORazonSocial());
    }

    agregarDocumentoSiFalta(donante, fila);
    agregarTelefonoSiFalta(donante, fila);
  }

  private void crearDonante(FilaDonanteCsv fila) {
    Contacto contactoEmail = new Contacto(fila.email(), TipoContacto.EMAIL);
    PerfilDeContacto perfil = new PerfilDeContacto(List.of(contactoEmail), contactoEmail);

    Donante donante = fila.tipoPersona() == TipoDonante.JURIDICO
        ? new Donante(fila.nombreORazonSocial(), null, null, perfil, new ArrayList<>())
        : new Donante(fila.nombreORazonSocial(), null, null, null, perfil);

    agregarDocumentoSiFalta(donante, fila);
    agregarTelefonoSiFalta(donante, fila);

    String password = generarPassword();
    Usuario usuario = new Usuario();
    usuario.setNombreDeUsuario(fila.email());
    usuario.setContraseña(password);
    donante.setUsuario(usuario);

    donanteRepository.save(donante);
    eventPublisher.publishEvent(new DonanteImportadoEvent(donante, password));
  }

  private void agregarDocumentoSiFalta(Donante donante, FilaDonanteCsv fila) {
    if (fila.tipoDocumento() == null
        || fila.numeroDocumento() == null
        || fila.numeroDocumento().isBlank()) {
      return;
    }

    donante.getDocumentos().add(new Documento(fila.tipoDocumento(), fila.numeroDocumento()));
  }

  private void agregarTelefonoSiFalta(Donante donante, FilaDonanteCsv fila) {
    if (fila.telefono() == null || fila.telefono().isBlank()) {
      return;
    }

    boolean yaTieneTelefono = donante.getPerfilDeContacto().getContactos().stream()
        .anyMatch(contacto -> contacto.getTipo() == TipoContacto.SMS
            && contacto.getContacto().equals(fila.telefono()));

    if (!yaTieneTelefono) {
      donante.agregarContacto(new Contacto(fila.telefono(), TipoContacto.SMS));
    }
  }

  private String generarPassword() {
    StringBuilder builder = new StringBuilder(LONGITUD_PASSWORD);
    for (int i = 0; i < LONGITUD_PASSWORD; i++) {
      builder.append(ALFABETO_PASSWORD.charAt(RANDOM.nextInt(ALFABETO_PASSWORD.length())));
    }
    return builder.toString();
  }
}
