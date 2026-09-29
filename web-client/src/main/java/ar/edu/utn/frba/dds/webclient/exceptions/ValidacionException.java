package ar.edu.utn.frba.dds.webclient.exceptions;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ValidacionException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final LinkedHashMap<String, String> errores;

  public ValidacionException(Map<String, String> errores) {
    super("Errores de validación: " + errores.keySet());
    this.errores = new LinkedHashMap<>(errores);
  }

  public Map<String, String> getErrores() {
    return Collections.unmodifiableMap(errores);
  }
}
