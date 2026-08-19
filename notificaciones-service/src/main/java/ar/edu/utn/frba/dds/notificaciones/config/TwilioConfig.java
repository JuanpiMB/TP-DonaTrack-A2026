package ar.edu.utn.frba.dds.notificaciones.config;

import com.twilio.Twilio;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TwilioConfig {
    private final String accountSid;
    private final String authToken;

    public TwilioConfig(
            @Value("${twilio.account.sid}") String accountSid,
            @Value("${twilio.auth.token}") String authToken
    ) {
        this.accountSid = accountSid;
        this.authToken = authToken;
    }

    @PostConstruct
    public void inicializarTwilio() {
        Twilio.init(this.accountSid, this.authToken);
        System.out.println("Twilio inicializado correctamente.");
    }
}