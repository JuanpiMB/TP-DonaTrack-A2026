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
public class NotificacionesDonanteService {

  private static final DateTimeFormatter FECHA_HORA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");

  private record Presentacion(String titulo, String icono, String enlace, String textoEnlace) {
  }

  private static final Map<String, Presentacion> POR_EVENTO = Map.of(
      "donante.bienvenida",
      new Presentacion("Te damos la bienvenida", "check", null, null),
      "donacion.asignada.donante",
      new Presentacion("Donación asignada", "caja", "/donante/donaciones", "Ver tus donaciones"),
      "ruta.iniciada.donante",
      new Presentacion("Donación en camino", "camion", "/donante/seguimiento", "Seguir la entrega"),
      "entrega.exitosa.donante",
      new Presentacion("Donación entregada", "check", "/donante/donaciones", "Ver tus donaciones"),
      "entrega.fallida.donante",
      new Presentacion("Entrega no concretada", "alerta", "/donante/donaciones", "Ver tus donaciones"),
      "mision.cumplida",
      new Presentacion("Misión cumplida", "check", "/donante/incentivos", "Ver tus incentivos"),
      "categoria.cambiada",
      new Presentacion("Subiste de categoría", "check", "/donante/incentivos", "Ver tus incentivos"),
      "donante.inactivo",
      new Presentacion("Te extrañamos", "caja", "/donante/como-donar", "Ver cómo donar"));

  private static final Presentacion GENERICA =
      new Presentacion("Aviso de DonaTrack", "alerta", null, null);

  private static final Map<String, String> CANALES = Map.of(
      "EMAIL", "correo electrónico",
      "SMS", "SMS",
      "WHATSAPP", "WhatsApp");

  private final NotificacionesApiService notificacionesApiService;

  public List<NotificacionVista> notificaciones() {
    return notificacionesApiService.obtenerMisNotificaciones().stream()
        .map(NotificacionesDonanteService::vista)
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
