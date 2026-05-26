package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.notificaciones.dtos.SolicitudNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.TipoEventoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;

public class TestSimulacionNotificaciones {
    public static void main(String[] args) {

        SolicitudNotificacionDTO solicitud = new SolicitudNotificacionDTO(
                "Franco Colapinto",
                "fran.colapa@mail.com",
                "1133445566",
                "Tu donación fue asignada correctamente.",
                "WHATSAPP",
                TipoEventoNotificacion.DONACION_ASIGNADA_A_DONANTE
        );

        NotificacionService notificacionService = new NotificacionService();

        Notificacion notificacion = notificacionService.enviarSolicitud(solicitud);

        System.out.println("Destinatario: " + notificacion.getDestinatario().getNombre());
        System.out.println("Mensaje: " + notificacion.getMensaje());
        System.out.println("Medio elegido: " + notificacion.getMedioElegido().getClass().getSimpleName());
        System.out.println("Tipo de evento: " + notificacion.getTipoEvento());
        System.out.println("Estado final: " + notificacion.getEstado());
        System.out.println("¿La notificación quedó completada? " + notificacion.estaCompletada());
    }
}