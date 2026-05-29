package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class ServicioDonacionesApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServicioDonacionesApplication.class, args);
	}

}
