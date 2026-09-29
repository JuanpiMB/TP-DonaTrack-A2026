package ar.edu.utn.frba.dds.webclient.services.internal;

import ar.edu.utn.frba.dds.webclient.dto.ApiRespuesta;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class WebApiCallerService {

  private final WebClient webClient;

  public WebApiCallerService() {
    this.webClient = WebClient.builder().build();
  }

  public <T> T get(String url, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(() -> webClient
        .get()
        .uri(url)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> List<T> getList(String url, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<List<T>>> tipoRespuesta =
        respuestaDe(ResolvableType.forClassWithGenerics(List.class, tipo));

    List<T> lista = datos(ejecutar(() -> webClient
        .get()
        .uri(url)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));

    return lista != null ? lista : List.of();
  }

  public <T> T post(String url, Object cuerpo, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(() -> webClient
        .post()
        .uri(url)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> T put(String url, Object cuerpo, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(() -> webClient
        .put()
        .uri(url)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  private static <T> ParameterizedTypeReference<ApiRespuesta<T>> respuestaDe(
      ResolvableType tipoDatos) {
    return ParameterizedTypeReference.forType(
        ResolvableType.forClassWithGenerics(ApiRespuesta.class, tipoDatos).getType());
  }

  private static <T> T datos(ApiRespuesta<T> respuesta) {
    return respuesta != null ? respuesta.getData() : null;
  }

  private <R> R ejecutar(Supplier<R> llamada) {
    try {
      return llamada.get();
    } catch (WebClientResponseException e) {
      throw new ServicioException("Error en llamada al API: " + e.getStatusCode(), e);
    } catch (WebClientRequestException e) {
      throw new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
    }
  }
}
