package ar.edu.utn.frba.dds.notificaciones.strategies;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;

public interface MedioDeNotificacion {
    TipoContacto medio();

    void notificar(Destinatario destinatario, String mensaje);
}