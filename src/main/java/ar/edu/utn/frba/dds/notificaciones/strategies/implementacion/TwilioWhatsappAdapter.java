package ar.edu.utn.frba.dds.notificaciones.strategies.implementacion;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("WHATSAPP")
public class TwilioWhatsappAdapter implements MedioDeNotificacion {
    private final String whatsappOrigen;

    public TwilioWhatsappAdapter(
            @Value("${twilio.whatsapp.from}") String whatsappOrigen
    ) {
        this.whatsappOrigen = whatsappOrigen;
    }

    @Override
    public TipoContacto medio() {
        return TipoContacto.WHATSAPP;
    }

    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        Message message = Message.creator(
                new PhoneNumber(formatearWhatsapp(destinatario.getContactoPreferido().getContacto())),
                new PhoneNumber(this.whatsappOrigen),
                mensaje
        ).create();

        System.out.println("WhatsApp enviado correctamente. SID: " + message.getSid());
    }

    private String formatearWhatsapp(String numeroWhatsapp) {
        if (numeroWhatsapp == null || numeroWhatsapp.isBlank()) {
            throw new RuntimeException("El destinatario no tiene número de WhatsApp configurado");
        }

        String numeroLimpio = numeroWhatsapp.trim();

        if (numeroLimpio.startsWith("whatsapp:")) {
            return numeroLimpio;
        }

        return "whatsapp:" + numeroLimpio;
    }
}