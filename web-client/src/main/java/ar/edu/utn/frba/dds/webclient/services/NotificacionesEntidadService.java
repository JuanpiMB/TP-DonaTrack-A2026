package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.notificaciones.NotificacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.NotificacionVista;
import ar.edu.utn.frba.dds.webclient.services.api.NotificacionesApiService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificacionesEntidadService {

  private static final DateTimeFormatter FECHA_HORA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");

  private record Presentacion(String titulo, String icono, String enlace, String textoEnlace) {
  }

  // Claves de evento que Notificaciones usa para las entidades (NotificacionFactory)
  private static final Map<String, Presentacion> POR_EVENTO = Map.of(
      "donacion.asignada.entidad",
      new Presentacion("Donación asignada", "caja", "/entidad/donaciones", "Ver donaciones"),
      "ruta.iniciada.entidad",
      new Presentacion("Entrega en camino", "camion", "/entidad/seguimiento", "Seguir la entrega"),
      "entrega.exitosa.entidad",
      new Presentacion("Recepción confirmada", "check", "/entidad/donaciones", "Ver donaciones"),
      "entrega.fallida.entidad",
      new Presentacion("Entrega no concretada", "alerta", "/entidad/donaciones", "Ver donaciones"));

  private static final Presentacion GENERICA =
      new Presentacion("Aviso de DonaTrack", "alerta", null, null);

  private static final Map<String, String> CANALES = Map.of(
      "EMAIL", "correo electrónico",
      "SMS", "SMS",
      "WHATSAPP", "WhatsApp");

  private final NotificacionesApiService notificacionesApiService;

  public List<NotificacionVista> notificaciones() {
    return notificacionesApiService.obtenerMisNotificaciones().stream()
        .map(NotificacionesEntidadService::vista)
        .toList();
  }

  private static NotificacionVista vista(NotificacionDTO notificacion) {
    Presentacion presentacion = notificacion.getClaveEvento() != null
        ? POR_EVENTO.getOrDefault(notificacion.getClaveEvento(), GENERICA)
        : GENERICA;

    boolean enviada = "ENVIADA".equals(notificacion.getEstado());

    return new NotificacionVista(
        presentacion.titulo(),
        notificacion.getMensaje(),
        notificacion.getFecha() != null ? notificacion.getFecha().format(FECHA_HORA) : null,
        notificacion.getFecha() != null ? notificacion.getFecha().toString() : null,
        enviada && notificacion.getMedio() != null ? CANALES.get(notificacion.getMedio()) : null,
        presentacion.icono(),
        presentacion.enlace(),
        presentacion.textoEnlace());
  }
}
