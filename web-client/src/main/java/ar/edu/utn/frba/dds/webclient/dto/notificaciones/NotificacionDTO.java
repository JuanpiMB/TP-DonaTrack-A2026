package ar.edu.utn.frba.dds.webclient.dto.notificaciones;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Data
public class NotificacionDTO {
  private UUID id;
  private String claveEvento;
  private String mensaje;
  private String medio;
  private String estado;
  private LocalDateTime fecha;
}
