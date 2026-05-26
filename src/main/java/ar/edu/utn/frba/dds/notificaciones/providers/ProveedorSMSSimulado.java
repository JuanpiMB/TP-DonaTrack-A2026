package ar.edu.utn.frba.dds.notificaciones.providers;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public class ProveedorSMSSimulado implements ProveedorDeNotificacion {

    @Override
    public void enviar(Destinatario destinatario, String mensaje) {
        System.out.println("=== Simulación de envío por SMS ===");
        System.out.println("Teléfono: " + destinatario.getTelefono());
        System.out.println("Mensaje: " + mensaje);
    }
}