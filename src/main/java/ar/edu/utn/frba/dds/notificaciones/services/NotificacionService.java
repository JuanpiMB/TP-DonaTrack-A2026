package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.notificaciones.dtos.NotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.NotificacionFactory;
import ar.edu.utn.frba.dds.notificaciones.registries.MedioNotificacionRegistry;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import org.springframework.stereotype.Service;

@Service
public class NotificacionService {
    private final EnviadorDeNotificaciones enviadorDeNotificaciones;
    private final MedioNotificacionRegistry medioNotificacionRegistry;

    public NotificacionService(
            EnviadorDeNotificaciones enviadorDeNotificaciones,
            MedioNotificacionRegistry medioNotificacionRegistry
    ) {
        this.enviadorDeNotificaciones = enviadorDeNotificaciones;
        this.medioNotificacionRegistry = medioNotificacionRegistry;
    }

    public Notificacion enviarSolicitud(NotificacionDTO solicitud) {
        MedioDeNotificacion medioElegido = this.medioNotificacionRegistry.obtenerMedio(
                solicitud.getMedio()
        );

        String mensaje = NotificacionFactory.crearMensaje(
                solicitud.getClaveEvento(),
                solicitud.getDestinatario(),
                solicitud.getDatosEvento()
        );

        Notificacion notificacion = new Notificacion(
                solicitud.getDestinatario(),
                mensaje,
                medioElegido,
                solicitud.getClaveEvento()
        );

        this.enviadorDeNotificaciones.enviarNotificacion(notificacion);

        return notificacion;
    }
}