package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.exceptions.SolicitudInvalidaException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ValidacionExceptionHandler {

  @ExceptionHandler(SolicitudInvalidaException.class)
  public ResponseEntity<?> solicitudInvalida(SolicitudInvalidaException excepcion) {
    return respuesta(excepcion.getErrores());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> camposInvalidos(MethodArgumentNotValidException excepcion) {
    Map<String, String> errores = new LinkedHashMap<>();
    excepcion.getBindingResult().getFieldErrors().forEach(error ->
        errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
    return respuesta(errores);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<?> cuerpoInvalido() {
    return respuesta(Map.of("solicitud",
        "El cuerpo debe ser un JSON válido con los tipos de datos correspondientes"));
  }

  private ResponseEntity<?> respuesta(Map<String, String> errores) {
    return ResponseEntity.badRequest().body(Map.of(
        "status", "error",
        "message", "Revisá los datos de la solicitud",
        "errores", errores));
  }
}
