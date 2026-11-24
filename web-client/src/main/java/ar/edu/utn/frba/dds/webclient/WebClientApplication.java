package ar.edu.utn.frba.dds.webclient;

import ar.edu.utn.frba.dds.common.observabilidad.ConfiguracionTrazas;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@ConfigurationPropertiesScan
@Import(ConfiguracionTrazas.class)
public class WebClientApplication {
  public static void main(String[] args) {
    SpringApplication.run(WebClientApplication.class, args);
  }

}