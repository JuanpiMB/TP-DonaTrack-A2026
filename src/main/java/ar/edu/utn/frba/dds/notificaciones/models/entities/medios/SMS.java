package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorSMSSimulado;

public class SMS implements MedioDeNotificacion {
    private ProveedorDeNotificacion proveedor;

    public SMS() {
        this.proveedor = new ProveedorSMSSimulado();
    }

    public SMS(ProveedorDeNotificacion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        this.proveedor.enviar(destinatario, mensaje);
    }
}