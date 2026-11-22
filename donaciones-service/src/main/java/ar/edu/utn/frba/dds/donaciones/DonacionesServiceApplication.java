package ar.edu.utn.frba.dds.donaciones;

import ar.edu.utn.frba.dds.common.observabilidad.ConfiguracionTrazas;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@Import(ConfiguracionTrazas.class)
@EnableScheduling
@EnableAsync
public class DonacionesServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(DonacionesServiceApplication.class, args);
  }

}
