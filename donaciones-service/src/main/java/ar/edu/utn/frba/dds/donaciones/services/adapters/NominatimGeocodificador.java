package ar.edu.utn.frba.dds.donaciones.services.adapters;

import ar.edu.utn.frba.dds.donaciones.services.ports.Geocodificador;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NominatimGeocodificador implements Geocodificador {

  private static final Logger log = LoggerFactory.getLogger(NominatimGeocodificador.class);
  private static final Duration ESPERA = Duration.ofSeconds(5);
  private static final String AGENTE = "DonaTrack/1.0 (TP DDS, UTN FRBA)";

  private final HttpClient httpClient = HttpClient.newBuilder()
      .connectTimeout(ESPERA)
      .version(HttpClient.Version.HTTP_1_1)
      .build();
  private final ObjectMapper objectMapper;
  private final String url;
  private final String zona;

  public NominatimGeocodificador(ObjectMapper objectMapper,
                                 @Value("${geocodificacion.url}") String url,
                                 @Value("${geocodificacion.zona:}") String zona) {
    this.objectMapper = objectMapper;
    this.url = url;
    this.zona = zona;
  }

  @Override
  public Optional<Coordenadas> geocodificar(String direccion) {
    if (direccion == null || direccion.isBlank()) {
      return Optional.empty();
    }
    URI consulta = URI.create(url + "/search?format=json&limit=1&countrycodes=ar&q="
        + URLEncoder.encode(direccion, StandardCharsets.UTF_8)
        + (zona.isBlank() ? "" : "&bounded=1&viewbox=" + zona));
    try {
      HttpResponse<String> respuesta = httpClient.send(
          HttpRequest.newBuilder(consulta)
              .timeout(ESPERA)
              .header("User-Agent", AGENTE)
              .header("Accept", "application/json")
              .GET()
              .build(),
          HttpResponse.BodyHandlers.ofString());
      if (respuesta.statusCode() != 200) {
        log.warn("Nominatim respondió {} al geocodificar '{}'", respuesta.statusCode(), direccion);
        return Optional.empty();
      }
      JsonNode resultados = objectMapper.readTree(respuesta.body());
      JsonNode primero = resultados.isArray() && !resultados.isEmpty() ? resultados.get(0) : null;
      if (primero == null || !primero.hasNonNull("lat") || !primero.hasNonNull("lon")) {
        log.warn("Nominatim no encontró la dirección '{}'", direccion);
        return Optional.empty();
      }
      return Optional.of(new Coordenadas(primero.get("lat").asDouble(),
          primero.get("lon").asDouble()));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("Se interrumpió la geocodificación de '{}'", direccion);
      return Optional.empty();
    } catch (Exception e) {
      log.warn("No se pudo geocodificar '{}': {}", direccion, e.toString());
      return Optional.empty();
    }
  }
}
