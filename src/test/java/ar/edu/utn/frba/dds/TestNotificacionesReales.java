package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.notificaciones.dtos.NotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.SendGridMailAdapter;
import ar.edu.utn.frba.dds.notificaciones.strategies.TwilioSMSAdapter;
import ar.edu.utn.frba.dds.notificaciones.strategies.TwilioWhatsappAdapter;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.services.EnviadorDeNotificaciones;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;

import java.util.HashMap;
import java.util.Map;

public class TestNotificacionesReales {
    public static void main(String[] args) {

        String medioAProbar = "WHATSAPP";

        Map<String, MedioDeNotificacion> medios = new HashMap<>();

        if (medioAProbar.equals("WHATSAPP")) {
            medios.put("WHATSAPP", new TwilioWhatsappAdapter());
        }

        if (medioAProbar.equals("SMS")) {
            medios.put("SMS", new TwilioSMSAdapter());
        }

        if (medioAProbar.equals("MAIL")) {
            medios.put("MAIL", new SendGridMailAdapter());
        }

        NotificacionService notificacionService = new NotificacionService(
                new EnviadorDeNotificaciones(),
                medios
        );

        Destinatario destinatario = new Destinatario(
                "Joaco",
                "jmarini@frba.utn.edu.ar",
                "+5491167568919",
                "+5491167568919",
                medios.get(medioAProbar)
        );

        Map<String, String> datosEvento = Map.of(
                "entidad", "Comedor Los Pibes"
        );

        NotificacionDTO solicitud = new NotificacionDTO(
                destinatario,
                medioAProbar,
                "donacion.asignada.donante",
                datosEvento
        );

        Notificacion notificacion = notificacionService.enviarSolicitud(solicitud);

        System.out.println("Destinatario: " + notificacion.getDestinatario().getNombre());
        System.out.println("Mensaje: " + notificacion.getMensaje());
        System.out.println("Medio elegido: " + notificacion.getMedioElegido().getClass().getSimpleName());
        System.out.println("Clave de evento: " + notificacion.getClaveEvento());
        System.out.println("Fecha de creación: " + notificacion.getFechaCreacion());
        System.out.println("Fecha de envío: " + notificacion.getFechaEnvio());
        System.out.println("Estado final: " + notificacion.getEstado());
        System.out.println("¿La notificación quedó completada? " + notificacion.estaCompletada());
    }
}