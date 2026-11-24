package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.ApiRespuesta;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class CategoriasPublicasApiService {

  private static final Logger log = LoggerFactory.getLogger(CategoriasPublicasApiService.class);

  private final WebClient webClient;
  private final String donacionesServiceUrl;

  public CategoriasPublicasApiService(
      @Value("${donaciones.service.url}") String donacionesServiceUrl) {
    this.webClient = WebClient.builder().build();
    this.donacionesServiceUrl = donacionesServiceUrl;
  }

  public List<CategoriaDTO> obtenerCategorias() {
    String url = donacionesServiceUrl + "/categorias";
    try {
      ApiRespuesta<List<CategoriaDTO>> respuesta = webClient
          .get()
          .uri(url)
          .retrieve()
          .bodyToMono(new ParameterizedTypeReference<ApiRespuesta<List<CategoriaDTO>>>() {})
          .block();
      return respuesta != null && respuesta.getData() != null ? respuesta.getData() : List.of();
    } catch (WebClientResponseException e) {
      log.error("La API respondió {} en {}", e.getStatusCode(), url);
      throw new ServicioException("Error en llamada al API: " + e.getStatusCode(), e);
    } catch (Exception e) {
      log.error("No se pudo consultar las categorías. tipo={}", e.getClass().getSimpleName());
      throw new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
    }
  }
}
