package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.logistica.domain.LotePlanificacion;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificadorDeRutasPort;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeneradorDeRutasAdapter implements PlanificadorDeRutasPort {

  @Value("${route-generator.base-url}")
  private String baseUrl;

  private final HttpClient httpClient = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(5))
      .version(HttpClient.Version.HTTP_1_1)
      .build();

  @Override
  public String solicitarPlanificacion(LotePlanificacion lote) {
    // TODO
    return UUID.randomUUID().toString();
  }
}
