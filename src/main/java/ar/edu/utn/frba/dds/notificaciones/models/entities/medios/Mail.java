package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public class Mail implements MedioDeNotificacion {
    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        System.out.println("=== SIMULACIÓN DE ENVÍO POR MAIL ===");
        System.out.println("Destinatario: " + destinatario.getNombre());
        System.out.println("Email: " + destinatario.getEmail());
        System.out.println("Mensaje: " + mensaje);
    }
}