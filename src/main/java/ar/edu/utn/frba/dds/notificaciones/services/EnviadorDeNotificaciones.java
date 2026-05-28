package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.Notificacion;
import org.springframework.stereotype.Service;

@Service
public class EnviadorDeNotificaciones {

    public void enviarNotificacion(Notificacion notificacion) {
        try {
            notificacion.enviar();
        } catch (Exception e) {
            System.err.println("Error enviando la notificación.");
            System.err.println("Medio: " + notificacion.getMedioElegido().getClass().getSimpleName());
            System.err.println("Detalle: " + e.getMessage());

            notificacion.marcarComoFallida();
        }
    }
}