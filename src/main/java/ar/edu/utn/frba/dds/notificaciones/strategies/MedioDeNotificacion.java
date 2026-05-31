package ar.edu.utn.frba.dds.notificaciones.strategies;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;

public interface MedioDeNotificacion {
    MedioNotificacion medio();

    void notificar(Destinatario destinatario, String mensaje);
}