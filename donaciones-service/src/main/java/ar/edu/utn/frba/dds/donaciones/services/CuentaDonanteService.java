package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.clients.AutenticacionClient;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.events.DonanteImportadoEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Para los donantes que da de alta el admin (formulario o CSV): la cuenta para ingresar vive
// en autenticacion-service, que genera la clave temporal; acá solo se manda por correo.
// Se llama después de guardar el donante (hace falta su id) y dentro de la misma transacción:
// si autenticación falla, el donante no queda guardado.
@Service
@RequiredArgsConstructor
public class CuentaDonanteService {

  private final AutenticacionClient autenticacionClient;
  private final ApplicationEventPublisher eventPublisher;

  public void crearCuenta(Donante donante) {
    AutenticacionClient.CuentaCreada cuenta = autenticacionClient.crearCuentaDonante(
        correoDe(donante), nombreDe(donante), donante.getTipo().name(), donante.getId());
    eventPublisher.publishEvent(new DonanteImportadoEvent(donante, cuenta.claveTemporal()));
  }

  public void crearCuenta(Donante donante, String autorizacion) {
    AutenticacionClient.CuentaCreada cuenta = autenticacionClient.crearCuentaDonante(
        correoDe(donante), nombreDe(donante), donante.getTipo().name(), donante.getId(), autorizacion);
    eventPublisher.publishEvent(new DonanteImportadoEvent(donante, cuenta.claveTemporal()));
  }

  // Donante importado con el esquema viejo (contraseña guardada acá): se le crea la cuenta
  // real y se borra la vieja, que ya no servía para ingresar
  public void migrarCuentaVieja(Donante donante) {
    crearCuenta(donante);
    donante.setUsuario(null);
  }

  public void migrarCuentaVieja(Donante donante, String autorizacion) {
    crearCuenta(donante, autorizacion);
    donante.setUsuario(null);
  }

  public static String correoDe(Donante donante) {
    return donante.getPerfilDeContacto().getContactos().stream()
        .filter(contacto -> contacto.getTipo() == TipoContacto.EMAIL)
        .map(contacto -> contacto.getContacto())
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "El donante necesita un correo para tener cuenta"));
  }

  private static String nombreDe(Donante donante) {
    return donante.getTipo() == TipoDonante.JURIDICO ? donante.getRazonSocial() : donante.getNombre();
  }
}
