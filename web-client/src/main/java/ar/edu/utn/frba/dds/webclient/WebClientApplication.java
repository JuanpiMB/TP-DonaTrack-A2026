package ar.edu.utn.frba.dds.webclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WebClientApplication {
  public static void main(String[] args) {
    SpringApplication.run(WebClientApplication.class, args);
  }

}
