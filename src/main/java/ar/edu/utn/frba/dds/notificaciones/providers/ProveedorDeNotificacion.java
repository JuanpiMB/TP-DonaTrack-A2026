package ar.edu.utn.frba.dds.notificaciones.providers;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public interface ProveedorDeNotificacion {
    void enviar(Destinatario destinatario, String mensaje);
}