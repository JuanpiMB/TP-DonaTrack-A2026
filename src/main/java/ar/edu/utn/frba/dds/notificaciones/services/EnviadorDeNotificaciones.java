package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones.Notificacion;

public class EnviadorDeNotificaciones {

    public void enviarNotificacion(Notificacion notificacion) {
        try {
            MedioDeNotificacion medio = notificacion.getMedioElegido();

            medio.notificar(
                    notificacion.getDestinatario(),
                    notificacion.getMensaje()
            );

            notificacion.marcarComoEnviada();

        } catch (Exception e) {
            notificacion.marcarComoFallida();
        }
    }
}