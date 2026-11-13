package ar.edu.utn.frba.dds.notificaciones.controllers;

import ar.edu.utn.frba.dds.notificaciones.responses.NotificacionResponse;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

  private final NotificacionService notificacionService;

  public NotificacionController(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  // El destinatario sale del idDominio del token, nunca de un parámetro
  @GetMapping("/mias")
  @PreAuthorize("hasAnyRole('ENTIDAD', 'DONANTE')")
  public ResponseEntity<?> obtenerMisNotificaciones(Authentication authentication) {
    List<NotificacionResponse> notificaciones = notificacionService
        .obtenerNotificacionesPorDestinatario(idDominio(authentication))
        .stream()
        .map(NotificacionResponse::desde)
        .toList();

    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", notificaciones
    ));
  }

  private static UUID idDominio(Authentication authentication) {
    if (!(authentication.getDetails() instanceof String idDominio) || idDominio.isBlank()) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "No se pudo identificar al destinatario autenticado");
    }
    try {
      return UUID.fromString(idDominio);
    } catch (IllegalArgumentException e) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "El identificador del destinatario no es válido");
    }
  }
}
