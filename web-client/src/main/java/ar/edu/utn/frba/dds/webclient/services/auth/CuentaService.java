package ar.edu.utn.frba.dds.webclient.services.auth;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.CambioClaveForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class CuentaService {

  private final AutenticacionApiService autenticacionApiService;

  public void cambiarClave(CambioClaveForm form) {
    validar(form);
    try {
      autenticacionApiService.cambiarClave(form.getClaveActual(), form.getClaveNueva());
    } catch (ServicioException e) {
      if (e.getCause() instanceof WebClientResponseException respuesta
          && respuesta.getStatusCode().value() == 422) {
        throw new ValidacionException(
            Map.of("claveActual", "La contraseña actual no es correcta."));
      }
      throw e;
    }
  }

  private static void validar(CambioClaveForm form) {
    Map<String, String> errores = new LinkedHashMap<>();
    if (vacio(form.getClaveActual())) {
      errores.put("claveActual", "Ingresá tu contraseña actual.");
    }
    if (vacio(form.getClaveNueva()) || form.getClaveNueva().length() < 8) {
      errores.put("claveNueva", "Ingresá una contraseña de al menos 8 caracteres.");
    } else if (form.getClaveNueva().equals(form.getClaveActual())) {
      errores.put("claveNueva", "La nueva tiene que ser distinta de la actual.");
    }
    if (form.getClaveRepetida() == null
        || !form.getClaveRepetida().equals(form.getClaveNueva())) {
      errores.put("claveRepetida", "Repetí exactamente la misma contraseña.");
    }
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
  }

  private static boolean vacio(String valor) {
    return valor == null || valor.isBlank();
  }
}
