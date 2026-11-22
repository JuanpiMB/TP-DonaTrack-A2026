package ar.edu.utn.frba.dds.webclient.services.internal;

import ar.edu.utn.frba.dds.webclient.dto.ApiRespuesta;
import ar.edu.utn.frba.dds.webclient.dto.PaginaDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.SesionVencidaException;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class WebApiCallerService {

  private static final Logger log = LoggerFactory.getLogger(WebApiCallerService.class);

  private final WebClient webClient;
  private final String autenticacionServiceUrl;

  public WebApiCallerService(
      @Value("${autenticacion.service.url}") String autenticacionServiceUrl) {
    this.webClient = WebClient.builder().build();
    this.autenticacionServiceUrl = autenticacionServiceUrl;
  }

  public <T> T get(String url, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(url, token -> webClient
        .get()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> List<T> getList(String url, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<List<T>>> tipoRespuesta =
        respuestaDe(ResolvableType.forClassWithGenerics(List.class, tipo));

    List<T> lista = datos(ejecutar(url, token -> webClient
        .get()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));

    return lista != null ? lista : List.of();
  }

  public <T> PaginaDTO<T> getPagina(String url, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<PaginaDTO<T>>> tipoRespuesta =
        respuestaDe(ResolvableType.forClassWithGenerics(PaginaDTO.class, tipo));

    return datos(ejecutar(url, token -> webClient
        .get()
        .uri(URI.create(url))
        .header("Authorization", "Bearer " + token)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> Optional<T> getOpcional(String url, Class<T> tipo) {
    try {
      return Optional.ofNullable(get(url, tipo));
    } catch (RecursoNoEncontradoException e) {
      return Optional.empty();
    }
  }

  public <T> T post(String url, Object cuerpo, Class<T> tipo) {
    return datos(ejecutar(url, pedidoPost(url, cuerpo, tipo)));
  }

  public <T> T post(String url, Object cuerpo, Class<T> tipo, String token) {
    try {
      return datos(pedidoPost(url, cuerpo, tipo).apply(token));
    } catch (Exception e) {
      throw fallo(url, e);
    }
  }

  // Manda un archivo como multipart/form-data, en la parte con el nombre que espera la API
  public <T> T postArchivo(String url, String parte, MultipartFile archivo, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    MultipartBodyBuilder cuerpo = new MultipartBodyBuilder();
    cuerpo.part(parte, archivo.getResource())
        .filename(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : parte);

    return postMultipart(url, cuerpo, tipoRespuesta);
  }

  // Varios archivos en la misma parte; cada uno conserva su tipo para que la API lo valide
  public <T> T postArchivos(String url, String parte, List<MultipartFile> archivos, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    MultipartBodyBuilder cuerpo = new MultipartBodyBuilder();
    for (MultipartFile archivo : archivos) {
      MultipartBodyBuilder.PartBuilder pedazo = cuerpo.part(parte, archivo.getResource())
          .filename(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : parte);
      if (archivo.getContentType() != null) {
        pedazo.contentType(MediaType.parseMediaType(archivo.getContentType()));
      }
    }

    return postMultipart(url, cuerpo, tipoRespuesta);
  }

  // Datos en JSON en una parte y cada archivo en la suya, todo en el mismo pedido
  public <T> T postDatosConArchivos(String url, String parteDatos, Object datos,
                                    Map<String, MultipartFile> archivos, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    MultipartBodyBuilder cuerpo = new MultipartBodyBuilder();
    cuerpo.part(parteDatos, datos, MediaType.APPLICATION_JSON);
    archivos.forEach((parte, archivo) -> {
      MultipartBodyBuilder.PartBuilder pedazo = cuerpo.part(parte, archivo.getResource())
          .filename(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : parte);
      if (archivo.getContentType() != null) {
        pedazo.contentType(MediaType.parseMediaType(archivo.getContentType()));
      }
    });

    return postMultipart(url, cuerpo, tipoRespuesta);
  }

  private <T> T postMultipart(String url, MultipartBodyBuilder cuerpo,
                              ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta) {
    return datos(ejecutar(url, token -> webClient
        .post()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(BodyInserters.fromMultipartData(cuerpo.build()))
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> T put(String url, Object cuerpo, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(url, token -> webClient
        .put()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> T patch(String url, Object cuerpo, Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(url, token -> webClient
        .patch()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public void delete(String url) {
    ejecutar(url, token -> webClient
        .delete()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .retrieve()
        .toBodilessEntity()
        .block());
  }

  private <T> Function<String, ApiRespuesta<T>> pedidoPost(String url, Object cuerpo,
                                                          Class<T> tipo) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return token -> webClient
        .post()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block();
  }

  private static <T> ParameterizedTypeReference<ApiRespuesta<T>> respuestaDe(
      ResolvableType tipoDatos) {
    return ParameterizedTypeReference.forType(
        ResolvableType.forClassWithGenerics(ApiRespuesta.class, tipoDatos).getType());
  }

  private static <T> T datos(ApiRespuesta<T> respuesta) {
    return respuesta != null ? respuesta.getData() : null;
  }

  private <R> R ejecutar(String url, Function<String, R> llamada) {
    try {
      return llamada.apply((String) sesionActual().getAttribute("accessToken"));
    } catch (WebClientResponseException.Unauthorized e) {
      return reintentar(url, llamada);
    } catch (Exception e) {
      throw fallo(url, e);
    }
  }

  private <R> R reintentar(String url, Function<String, R> llamada) {
    String token = renovarToken();
    try {
      return llamada.apply(token);
    } catch (Exception e) {
      throw fallo(url, e);
    }
  }

  private String renovarToken() {
    String url = autenticacionServiceUrl + "/auth/refresh";
    HttpSession sesion = sesionActual();
    try {
      ApiRespuesta<TokensDTO> respuesta = webClient
          .post()
          .uri(url)
          .bodyValue(Map.of("refreshToken", sesion.getAttribute("refreshToken")))
          .retrieve()
          .bodyToMono(new ParameterizedTypeReference<ApiRespuesta<TokensDTO>>() {})
          .block();
      TokensDTO tokens = respuesta.getData();
      sesion.setAttribute("accessToken", tokens.getAccessToken());
      sesion.setAttribute("refreshToken", tokens.getRefreshToken());
      log.info("Se renovó el token de acceso");
      return tokens.getAccessToken();
    } catch (WebClientResponseException e) {
      log.warn("La API respondió {} en {}; se cierra la sesión", e.getStatusCode(), url);
      throw new SesionVencidaException("No se pudo renovar el token", e);
    } catch (Exception e) {
      log.warn("No se pudo renovar la sesión. tipo={}", e.getClass().getSimpleName());
      throw new SesionVencidaException("No se pudo renovar el token", e);
    }
  }

  private static HttpSession sesionActual() {
    ServletRequestAttributes atributos =
        (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    return atributos.getRequest().getSession();
  }

  private static ServicioException fallo(String url, Exception e) {
    if (e instanceof WebClientResponseException respuesta) {
      log.error("Una llamada interna respondió HTTP {}", respuesta.getStatusCode());
      if (respuesta.getStatusCode().value() == 404) {
        return new RecursoNoEncontradoException("No encontrado: " + url, e);
      }
      return new ServicioException("Error en llamada al API: " + respuesta.getStatusCode(), e);
    }
    log.error("No se pudo completar la llamada interna. tipo={}", e.getClass().getSimpleName());
    return new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
  }
}
