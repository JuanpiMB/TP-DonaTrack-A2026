package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.providers.ProveedorWhatsAppSimulado;

public class WhatsApp implements MedioDeNotificacion {
    private ProveedorDeNotificacion proveedor;

    public WhatsApp() {
        this.proveedor = new ProveedorWhatsAppSimulado();
    }

    public WhatsApp(ProveedorDeNotificacion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        this.proveedor.enviar(destinatario, mensaje);
    }
}