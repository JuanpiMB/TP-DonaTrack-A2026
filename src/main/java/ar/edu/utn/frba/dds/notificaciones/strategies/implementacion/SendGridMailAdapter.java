package ar.edu.utn.frba.dds.notificaciones.strategies.implementacion;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("MAIL")
public class SendGridMailAdapter implements MedioDeNotificacion {
    private final String apiKey;
    private final String emailOrigen;
    private final String nombreOrigen;

    public SendGridMailAdapter(
            @Value("${sendgrid.api.key}") String apiKey,
            @Value("${sendgrid.email.from}") String emailOrigen,
            @Value("${sendgrid.name.from:DonaTrack}") String nombreOrigen
    ) {
        this.apiKey = apiKey;
        this.emailOrigen = emailOrigen;
        this.nombreOrigen = nombreOrigen;
    }

    @Override
    public MedioNotificacion medio() {
        return MedioNotificacion.MAIL;
    }

    @Override
    public void notificar(Destinatario destinatario, String mensaje) {
        validarEmailDestinatario(destinatario);

        Email from = new Email(this.emailOrigen, this.nombreOrigen);
        Email to = new Email(destinatario.getEmail());
        Content content = new Content("text/plain", mensaje);

        com.sendgrid.helpers.mail.Mail mail = new com.sendgrid.helpers.mail.Mail(
                from,
                "Notificación de DonaTrack",
                to,
                content
        );

        SendGrid sendGrid = new SendGrid(this.apiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            Response response = sendGrid.api(request);

            if (response.getStatusCode() < 200 || response.getStatusCode() >= 300) {
                throw new RuntimeException(
                        "Error enviando mail con SendGrid. Status: "
                                + response.getStatusCode()
                                + ". Body: "
                                + response.getBody()
                );
            }

            System.out.println("Mail enviado correctamente con SendGrid. Status: " + response.getStatusCode());

        } catch (IOException e) {
            throw new RuntimeException("Error de comunicación con SendGrid", e);
        }
    }

    private void validarEmailDestinatario(Destinatario destinatario) {
        if (destinatario.getEmail() == null || destinatario.getEmail().isBlank()) {
            throw new RuntimeException("El destinatario no tiene email configurado");
        }
    }
}