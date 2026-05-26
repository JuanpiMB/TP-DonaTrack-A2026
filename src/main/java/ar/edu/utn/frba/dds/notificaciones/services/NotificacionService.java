package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.notificaciones.dtos.SolicitudNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.Mail;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.SMS;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.WhatsApp;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones.Notificacion;

import java.util.HashMap;
import java.util.Map;

public class NotificacionService {
    private EnviadorDeNotificaciones enviadorDeNotificaciones;
    private Map<String, MedioDeNotificacion> mediosDisponibles;

    public NotificacionService() {
        this.enviadorDeNotificaciones = new EnviadorDeNotificaciones();
        this.mediosDisponibles = mediosSimulados();
    }

    public NotificacionService(
            EnviadorDeNotificaciones enviadorDeNotificaciones,
            Map<String, MedioDeNotificacion> mediosDisponibles
    ) {
        this.enviadorDeNotificaciones = enviadorDeNotificaciones;
        this.mediosDisponibles = mediosDisponibles;
    }

    public Notificacion enviarSolicitud(SolicitudNotificacionDTO solicitud) {
        MedioDeNotificacion medioElegido = this.obtenerMedio(solicitud.getMedio());

        Destinatario destinatario = new Destinatario(
                solicitud.getNombreDestinatario(),
                solicitud.getEmailDestinatario(),
                solicitud.getTelefonoDestinatario(),
                medioElegido
        );

        Notificacion notificacion = new Notificacion(
                destinatario,
                solicitud.getMensaje(),
                medioElegido,
                solicitud.getTipoEvento()
        );

        this.enviadorDeNotificaciones.enviarNotificacion(notificacion);

        return notificacion;
    }

    private MedioDeNotificacion obtenerMedio(String medio) {
        String claveMedio = this.normalizarMedio(medio);

        MedioDeNotificacion medioEncontrado = this.mediosDisponibles.get(claveMedio);

        if (medioEncontrado == null) {
            throw new RuntimeException("Medio de notificación no soportado: " + medio);
        }

        return medioEncontrado;
    }

    private String normalizarMedio(String medio) {
        if (medio == null) {
            throw new RuntimeException("Debe indicarse un medio de notificación");
        }

        return medio.trim().toUpperCase();
    }

    private static Map<String, MedioDeNotificacion> mediosSimulados() {
        Map<String, MedioDeNotificacion> medios = new HashMap<>();

        medios.put("MAIL", new Mail());
        medios.put("SMS", new SMS());
        medios.put("WHATSAPP", new WhatsApp());

        return medios;
    }
}