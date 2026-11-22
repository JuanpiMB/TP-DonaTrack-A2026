package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class N8nDifusionService {

  @Value("${n8n.webhook.insignia-obtenida}")
  private String webhookUrl;

  private final HttpClient httpClient =
          HttpClient.newBuilder()
                  .connectTimeout(
                          Duration.ofSeconds(5)
                  )
                  .version(
                          HttpClient.Version.HTTP_1_1
                  )
                  .build();

    public boolean difundirInsignia(
            InsigniaObtenida insigniaObtenida
    ) {

        if (!insigniaObtenida.isEsVisible()) {
            return false;
        }

        String payload =
                buildPayload(
                        insigniaObtenida
                );

        try {

            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(
                                    URI.create(
                                            webhookUrl
                                    )
                            )
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .timeout(
                                    Duration.ofSeconds(30)
                            )
                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(payload)
                            )
                            .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            int statusCode =
                    response.statusCode();

            System.out.println(
                    "[N8n] Difusión enviada - status: "
                            + statusCode
            );

            return statusCode >= 200
                    && statusCode < 300;

        } catch (Exception e) {

            System.err.println(
                    "[N8n] Error al llamar al webhook: "
                            + e.getClass().getSimpleName()
            );

            return false;
        }
    }

  private String buildPayload(
          InsigniaObtenida insigniaObtenida
  ) {

    return String.format(
            "{\"donanteId\": \"%s\", "
                    + "\"nombreDonante\": \"%s\", "
                    + "\"handleBluesky\": \"%s\", "
                    + "\"insignia\": {"
                    + "\"nombre\": \"%s\", "
                    + "\"descripcion\": \"%s\""
                    + "}}",

            insigniaObtenida
                    .getDonante()
                    .getId(),

            insigniaObtenida
                    .getDonanteNombre(),

            insigniaObtenida
                    .getHandleBluesky(),

            insigniaObtenida
                    .getInsignia()
                    .getNombre(),

            insigniaObtenida
                    .getInsignia()
                    .getDescripcion()
    );
  }
}
