package ar.edu.utn.frba.dds.notificaciones.providers;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public class ProveedorMailSimulado implements ProveedorDeNotificacion {

    @Override
    public void enviar(Destinatario destinatario, String mensaje) {
        System.out.println("=== Simulación de envío por MAIL ===");
        System.out.println("Para: " + destinatario.getEmail());
        System.out.println("Mensaje: " + mensaje);
    }
}