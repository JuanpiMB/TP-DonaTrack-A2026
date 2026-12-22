package ar.edu.utn.frba.dds.notificaciones.responses;

import ar.edu.utn.frba.dds.notificaciones.domain.notificacion.Notificacion;
import java.time.LocalDateTime;
import java.util.UUID;

public record NotificacionResponse(
    UUID id,
    String claveEvento,
    String mensaje,
    String medio,
    String estado,
    LocalDateTime fecha
) {

  public static NotificacionResponse desde(Notificacion notificacion) {
    return new NotificacionResponse(
        notificacion.getIdNotificacion(),
        notificacion.getClaveEvento(),
        notificacion.getMensaje(),
        notificacion.getMedioElegido().name(),
        notificacion.getEstado().name(),
        notificacion.getFechaCreacion());
  }
}
