package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.ApiRespuesta;
import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.FotoDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class EntregasPublicasApiService {

  private static final Logger log = LoggerFactory.getLogger(EntregasPublicasApiService.class);

  private final WebClient webClient;
  private final String logisticaServiceUrl;

  public EntregasPublicasApiService(
      @Value("${logistica.service.url}") String logisticaServiceUrl) {
    this.webClient = WebClient.builder().build();
    this.logisticaServiceUrl = logisticaServiceUrl;
  }

  public List<EntregaRecibidaDTO> obtenerEntregasRecibidas() {
    String url = logisticaServiceUrl + "/entregas/recibidas";
    try {
      ApiRespuesta<List<EntregaRecibidaDTO>> respuesta = webClient
          .get()
          .uri(url)
          .retrieve()
          .bodyToMono(new ParameterizedTypeReference<ApiRespuesta<List<EntregaRecibidaDTO>>>() {})
          .block();
      return respuesta != null && respuesta.getData() != null ? respuesta.getData() : List.of();
    } catch (WebClientResponseException e) {
      log.error("La API respondió {} en {}", e.getStatusCode(), url);
      throw new ServicioException("Error en llamada al API: " + e.getStatusCode(), e);
    } catch (Exception e) {
      log.error("No se pudo completar la llamada a {}", url, e);
      throw new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
    }
  }

  public Optional<FotoDTO> buscarFoto(String idFoto) {
    String url = logisticaServiceUrl + "/fotos/{idFoto}";
    try {
      ResponseEntity<byte[]> respuesta = webClient
          .get()
          .uri(url, idFoto)
          .retrieve()
          .toEntity(byte[].class)
          .block();
      if (respuesta == null || respuesta.getBody() == null) {
        return Optional.empty();
      }
      MediaType tipo = respuesta.getHeaders().getContentType();
      return Optional.of(new FotoDTO(respuesta.getBody(),
          tipo != null ? tipo.toString() : MediaType.APPLICATION_OCTET_STREAM_VALUE));
    } catch (WebClientResponseException.NotFound e) {
      return Optional.empty();
    } catch (WebClientResponseException e) {
      log.error("La API respondió {} en {}", e.getStatusCode(), url);
      throw new ServicioException("Error en llamada al API: " + e.getStatusCode(), e);
    } catch (Exception e) {
      log.error("No se pudo completar la llamada a {}", url, e);
      throw new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
    }
  }
}
