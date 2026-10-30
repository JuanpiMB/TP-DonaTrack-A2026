package ar.edu.utn.frba.dds.donaciones.exceptions;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SolicitudInvalidaException extends ResponseStatusException {

  private final Map<String, String> errores;

  public SolicitudInvalidaException(Map<String, String> errores) {
    super(HttpStatus.BAD_REQUEST, "Revisá los datos de la solicitud");
    this.errores = Collections.unmodifiableMap(new LinkedHashMap<>(errores));
  }

  public Map<String, String> getErrores() {
    return errores;
  }
}
