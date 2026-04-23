package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public class WhatsApp implements MedioDeNotificacion {
    @Override
    public void notificar(Destinatario destinatario, String mensaje){
        System.out.println("=== SIMULACIÓN DE ENVÍO POR WHATSAPP ===");
        System.out.println("Destinatario: " + destinatario.getNombre());
        System.out.println("Teléfono: " + destinatario.getTelefono());
        System.out.println("Mensaje: " + mensaje);
    }
}