package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorMailSimulado;

public class Mail implements MedioDeNotificacion {
    private ProveedorDeNotificacion proveedor;

    public Mail() {
        this.proveedor = new ProveedorMailSimulado();
    }

    public Mail(ProveedorDeNotificacion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        this.proveedor.enviar(destinatario, mensaje);
    }
}