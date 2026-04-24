package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.Mail;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.WhatsApp;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones.ServiceNotificator;

public class TestSimulacionNotificaciones {
    public static void main(String[] args) {

        MedioDeNotificacion medioPreferido = new Mail();
        MedioDeNotificacion medioElegido = new WhatsApp();

        Destinatario destinatario = new Destinatario(
                "Franco Colapinto",
                "fran.colapa@mail.com",
                "1133445566",
                medioPreferido
        );

        Notificacion notificacion = new Notificacion(
                destinatario,
                "Tu donación fue asignada correctamente.",
                medioElegido
        );

        ServiceNotificator serviceNotificator = new ServiceNotificator();

        System.out.println("¿La notificación estaba completada antes del envío? " + notificacion.estaCompletada());

        serviceNotificator.enviarNotificacion(notificacion);

        System.out.println("¿La notificación quedó completada después del envío? " + notificacion.estaCompletada());
    }
}