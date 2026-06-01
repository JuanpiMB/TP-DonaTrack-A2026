package ar.edu.utn.frba.dds.notificaciones.strategies.implementacion;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("SMS")
public class TwilioSMSAdapter implements MedioDeNotificacion {
    private final String smsOrigen;

    public TwilioSMSAdapter(
            @Value("${twilio.sms.from}") String smsOrigen
    ) {
        this.smsOrigen = smsOrigen;
    }

    @Override
    public TipoContacto medio() {
        return TipoContacto.SMS;
    }

    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        Message message = Message.creator(
                new PhoneNumber(formatearTelefono(destinatario.getContactoPreferido().getContacto())),
                new PhoneNumber(this.smsOrigen),
                mensaje
        ).create();


        System.out.println("SMS enviado correctamente. SID: " + message.getSid());
    }

    private String formatearTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new RuntimeException("El destinatario no tiene teléfono configurado");
        }

        return telefono.trim();
    }
}