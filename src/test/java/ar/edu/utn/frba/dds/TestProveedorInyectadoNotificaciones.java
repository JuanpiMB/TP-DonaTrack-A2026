package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.notificaciones.dtos.SolicitudNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.TipoEventoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.Mail;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.SMS;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.WhatsApp;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorWhatsAppPrueba;
import ar.edu.utn.frba.dds.notificaciones.services.EnviadorDeNotificaciones;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;

import java.util.HashMap;
import java.util.Map;

public class TestProveedorInyectadoNotificaciones {
    public static void main(String[] args) {

        Map<String, MedioDeNotificacion> medios = new HashMap<>();

        medios.put("MAIL", new Mail());
        medios.put("SMS", new SMS());
        medios.put("WHATSAPP", new WhatsApp(new ProveedorWhatsAppPrueba()));

        NotificacionService notificacionService = new NotificacionService(
                new EnviadorDeNotificaciones(),
                medios
        );

        SolicitudNotificacionDTO solicitud = new SolicitudNotificacionDTO(
                "Franco Colapinto",
                "fran.colapa@mail.com",
                "1133445566",
                "Tu donación fue asignada correctamente.",
                "WHATSAPP",
                TipoEventoNotificacion.DONACION_ASIGNADA_A_DONANTE
        );

        Notificacion notificacion = notificacionService.enviarSolicitud(solicitud);

        System.out.println("Estado final: " + notificacion.getEstado());
        System.out.println("¿La notificación quedó completada? " + notificacion.estaCompletada());
    }
}