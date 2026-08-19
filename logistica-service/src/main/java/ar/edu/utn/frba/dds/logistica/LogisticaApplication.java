package ar.edu.utn.frba.dds.logistica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class LogisticaApplication {
  public static void main(String[] args) {
    SpringApplication.run(LogisticaApplication.class, args);
  }

}
