package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public interface MedioDeNotificacion {
    public default void notificar(Destinatario destinatario, String mensaje){
        //TODO
    }
}
