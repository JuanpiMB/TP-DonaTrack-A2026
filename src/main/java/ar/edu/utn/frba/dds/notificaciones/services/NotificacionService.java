package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.notificaciones.factory.NotificacionFactory;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.registries.MedioNotificacionRegistry;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class NotificacionService {
    private final MedioNotificacionRegistry medioNotificacionRegistry;

    public NotificacionService(MedioNotificacionRegistry medioNotificacionRegistry) {
        this.medioNotificacionRegistry = medioNotificacionRegistry;
    }

    public Notificacion procesarYEnviar(Destinatario destinatario, String medioRequerido, String claveEvento, Map<String, String> datosEvento){
        String mensajeRenderizado = NotificacionFactory.crearMensaje(
            claveEvento,
            destinatario,
            datosEvento
        );

        Notificacion notificacion = new Notificacion(
            destinatario,
            mensajeRenderizado,
            medioRequerido,
            claveEvento
        );

        MedioDeNotificacion adaptador = this.medioNotificacionRegistry.obtenerMedio(medioRequerido);

        try {
            adaptador.notificar(destinatario, mensajeRenderizado);
            notificacion.marcarComoEnviada();
        } catch (Exception e) {
            System.err.println("Error enviando notificación por " + medioRequerido + ": " + e.getMessage());
            notificacion.marcarComoFallida();
        }

        return notificacion;
    }
}