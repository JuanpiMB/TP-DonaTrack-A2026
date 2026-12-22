package ar.edu.utn.frba.dds.logistica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class LogisticaServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(LogisticaServiceApplication.class, args);
  }

}
