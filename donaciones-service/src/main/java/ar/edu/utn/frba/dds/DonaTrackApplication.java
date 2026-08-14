package ar.edu.utn.frba.dds;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DonaTrackApplication {
	public static void main(String[] args) {
		SpringApplication.run(DonaTrackApplication.class, args);
	}

}
