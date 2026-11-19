package ar.edu.utn.frba.dds.webclient.services.auth;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.RestablecimientoClaveForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class RecuperacionClaveService {

  public static final String ENLACE_VENCIDO = "enlace";

  private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final int GONE = 410;

  private final AutenticacionApiService autenticacionApiService;

  public void pedir(String correo) {
    if (correo == null || !CORREO.matcher(correo.trim()).matches()) {
      throw new ValidacionException(
          Map.of("correo", "Ingresá un correo válido, con arroba y dominio."));
    }
    autenticacionApiService.pedirRecuperacionClave(correo.trim());
  }

  public void restablecer(RestablecimientoClaveForm form) {
    validar(form);
    try {
      autenticacionApiService.restablecerClave(form.getToken(), form.getClaveNueva());
    } catch (ServicioException e) {
      if (e.getCause() instanceof WebClientResponseException respuesta
          && respuesta.getStatusCode().value() == GONE) {
        throw enlaceVencido();
      }
      throw e;
    }
  }

  private static void validar(RestablecimientoClaveForm form) {
    if (form.getToken() == null || form.getToken().isBlank()) {
      throw enlaceVencido();
    }
    Map<String, String> errores = new LinkedHashMap<>();
    if (form.getClaveNueva() == null || form.getClaveNueva().length() < 8) {
      errores.put("claveNueva", "Ingresá una contraseña de al menos 8 caracteres.");
    }
    if (form.getClaveRepetida() == null
        || !form.getClaveRepetida().equals(form.getClaveNueva())) {
      errores.put("claveRepetida", "Repetí exactamente la misma contraseña.");
    }
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
  }

  private static ValidacionException enlaceVencido() {
    return new ValidacionException(
        Map.of(ENLACE_VENCIDO, "El enlace no es válido o ya venció."));
  }
}
