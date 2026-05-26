package ar.edu.utn.frba.dds.notificaciones.providers;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public class ProveedorWhatsAppSimulado implements ProveedorDeNotificacion {

    @Override
    public void enviar(Destinatario destinatario, String mensaje) {
        System.out.println("=== Simulación de envío por WHATSAPP ===");
        System.out.println("WhatsApp: " + destinatario.getTelefono());
        System.out.println("Mensaje: " + mensaje);
    }
}