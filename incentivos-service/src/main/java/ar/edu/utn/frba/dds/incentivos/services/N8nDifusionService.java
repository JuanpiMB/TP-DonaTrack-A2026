package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class N8nDifusionService {

  private static final String WEBHOOK_URL = "http://127.0.0.1:5678/webhook/insignia-obtenida";
  private final HttpClient httpClient = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(5))
      .version(HttpClient.Version.HTTP_1_1)
      .build();

  public void difundirInsignia(InsigniaObtenida insigniaObtenida) {
    if (!insigniaObtenida.isEsVisible()) {
      return;
    }

    String payload = buildPayload(insigniaObtenida);

    try {
      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(WEBHOOK_URL))
          .header("Content-Type", "application/json")
          .timeout(Duration.ofSeconds(30))
          .POST(HttpRequest.BodyPublishers.ofString(payload))
          .build();

      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      System.out.println("[N8n] Difusión enviada - status: " + response.statusCode());
    } catch (Exception e) {
      System.err.println("[N8n] Error al llamar al webhook: " + e.getMessage());
    }
  }

  private String buildPayload(InsigniaObtenida io) {
    return String.format(
        "{\"donanteId\": \"%s\", \"nombreDonante\": \"%s\", \"handleBluesky\": \"%s\","
            + " \"insignia\": {\"nombre\": \"%s\", \"descripcion\": \"%s\"}}",
        io.getDonanteId(),
        io.getDonanteNombre(),
        io.getHandleBluesky(),
        io.getInsignia().getNombre(),
        io.getInsignia().getDescripcion()
    );
  }
}
