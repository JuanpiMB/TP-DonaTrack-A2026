package ar.edu.utn.frba.dds.notificaciones.providers;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public class ProveedorWhatsAppPrueba implements ProveedorDeNotificacion {

    @Override
    public void enviar(Destinatario destinatario, String mensaje) {
        System.out.println("=== ENVÍO POR PROVEEDOR WHATSAPP DE PRUEBA ===");
        System.out.println("Destinatario: " + destinatario.getNombre());
        System.out.println("Teléfono: " + destinatario.getTelefono());
        System.out.println("Mensaje enviado: " + mensaje);
    }
}