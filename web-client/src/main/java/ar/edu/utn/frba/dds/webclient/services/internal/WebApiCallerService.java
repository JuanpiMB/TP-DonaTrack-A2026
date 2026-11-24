package ar.edu.utn.frba.dds.webclient.services.internal;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

import ar.edu.utn.frba.dds.webclient.dto.ApiRespuesta;
import ar.edu.utn.frba.dds.webclient.dto.PaginaDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.SesionVencidaException;
import io.micrometer.common.KeyValue;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientRequestObservationContext;
import org.springframework.web.reactive.function.client.DefaultClientRequestObservationConvention;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class WebApiCallerService {

  private static final Logger log = LoggerFactory.getLogger(WebApiCallerService.class);
  private static final Pattern ID_INSIGNIA = Pattern.compile("(/insignias)/.*$");
  private static final Set<String> SEGMENTOS_ESTATICOS = Set.of(
      "aceptar", "activas", "actual", "admin", "administrador", "auth", "camiones",
      "categoria", "categorias", "choferes", "clave", "confirmada", "cuentas-pendientes",
      "dominio", "donaciones", "donantes", "entidades", "entregas", "estado",
      "fin-de-periodo", "google", "importaciones", "importar", "incentivos", "iniciar",
      "insignias", "matchmaking", "metricas", "mias", "mis-asignadas", "mision-activa",
      "misiones-completadas", "necesidades", "no-satisfactoria", "nombre", "notificaciones", "pendientes",
      "planificacion", "posicion", "propuestas", "rankings", "recuperacion", "refresh",
      "registro", "representantes", "restablecimiento", "resultados", "resultantes",
      "rutas", "subcategorias", "ultimo", "usuario");

  private final WebClient webClient;
  private final String autenticacionServiceUrl;

  public WebApiCallerService(
      @Value("${autenticacion.service.url}") String autenticacionServiceUrl,
      WebClient.Builder webClientBuilder) {
    this.webClient = webClientBuilder
        .observationConvention(new DefaultClientRequestObservationConvention() {
          @Override
          protected KeyValue uri(ClientRequestObservationContext context) {
            if (context.getRequest() == null) {
              return super.uri(context);
            }
            String url = context.getRequest().url().toString();
            return KeyValue.of("uri", destinoParaLog(url).ruta());
          }
        })
        .build();
    this.autenticacionServiceUrl = autenticacionServiceUrl;
  }

  public <T> T get(String url, Class<T> tipo) {
    return get(url, tipo, false);
  }

  private <T> T get(String url, Class<T> tipo, boolean opcional) {
    ParameterizedTypeReference<ApiRespuesta<T>> tipoRespuesta =
        respuestaDe(ResolvableType.forClass(tipo));

    return datos(ejecutar(GET, url, opcional, token -> webClient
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

    List<T> lista = datos(ejecutar(GET, url, token -> webClient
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

    return datos(ejecutar(GET, url, token -> webClient
        .get()
        .uri(URI.create(url))
        .header("Authorization", "Bearer " + token)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public <T> Optional<T> getOpcional(String url, Class<T> tipo) {
    try {
      return Optional.ofNullable(get(url, tipo, true));
    } catch (RecursoNoEncontradoException e) {
      return Optional.empty();
    }
  }

  public <T> T post(String url, Object cuerpo, Class<T> tipo) {
    return datos(ejecutar(POST, url, pedidoPost(url, cuerpo, tipo)));
  }

  public <T> T post(String url, Object cuerpo, Class<T> tipo, String token) {
    try {
      return datos(pedidoPost(url, cuerpo, tipo).apply(token));
    } catch (Exception e) {
      throw fallo(POST, url, false, e);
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
    return datos(ejecutar(POST, url, token -> webClient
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

    return datos(ejecutar(PUT, url, token -> webClient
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

    return datos(ejecutar(PATCH, url, token -> webClient
        .patch()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(tipoRespuesta)
        .block()));
  }

  public void delete(String url) {
    ejecutar(DELETE, url, token -> webClient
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

  private <R> R ejecutar(HttpMethod metodo, String url, Function<String, R> llamada) {
    return ejecutar(metodo, url, false, llamada);
  }

  private <R> R ejecutar(HttpMethod metodo, String url, boolean opcional,
                         Function<String, R> llamada) {
    try {
      return llamada.apply((String) sesionActual().getAttribute("accessToken"));
    } catch (WebClientResponseException.Unauthorized e) {
      return reintentar(metodo, url, opcional, llamada);
    } catch (Exception e) {
      throw fallo(metodo, url, opcional, e);
    }
  }

  private <R> R reintentar(HttpMethod metodo, String url, boolean opcional,
                          Function<String, R> llamada) {
    String token = renovarToken();
    try {
      return llamada.apply(token);
    } catch (Exception e) {
      throw fallo(metodo, url, opcional, e);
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
      registrarRespuesta(Level.WARN, POST, destinoParaLog(url), e.getStatusCode().value(),
          "error");
      throw new SesionVencidaException("No se pudo renovar el token", e);
    } catch (Exception e) {
      registrarFalloDeConexion(Level.WARN, POST, destinoParaLog(url), e);
      throw new SesionVencidaException("No se pudo renovar el token", e);
    }
  }

  private static HttpSession sesionActual() {
    ServletRequestAttributes atributos =
        (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    return atributos.getRequest().getSession();
  }

  private static ServicioException fallo(HttpMethod metodo, String url, boolean opcional,
                                         Exception e) {
    DestinoApi destino = destinoParaLog(url);
    if (e instanceof WebClientResponseException respuesta) {
      int estado = respuesta.getStatusCode().value();
      boolean ausenciaEsperada = opcional && estado == HttpStatus.NOT_FOUND.value();
      registrarRespuesta(ausenciaEsperada ? Level.DEBUG : Level.ERROR, metodo, destino, estado,
          ausenciaEsperada ? "sin_recurso" : "error");
      if (estado == HttpStatus.NOT_FOUND.value()) {
        return new RecursoNoEncontradoException("No encontrado: " + url, e);
      }
      return new ServicioException("Error en llamada al API: " + respuesta.getStatusCode(), e);
    }
    registrarFalloDeConexion(Level.ERROR, metodo, destino, e);
    return new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
  }

  private static void registrarRespuesta(Level nivel, HttpMethod metodo, DestinoApi destino,
                                         int estado, String resultado) {
    log.atLevel(nivel).log(
        "evento=llamada_interna resultado={} operacion=\"{} {}\" destino={} estado_http={}",
        resultado, metodo, destino.ruta(), destino.servicio(), estado);
  }

  private static void registrarFalloDeConexion(Level nivel, HttpMethod metodo, DestinoApi destino,
                                               Exception e) {
    log.atLevel(nivel).log(
        "evento=llamada_interna resultado=error operacion=\"{} {}\" destino={} tipo={}",
        metodo, destino.ruta(), destino.servicio(), e.getClass().getSimpleName());
  }

  private static DestinoApi destinoParaLog(String url) {
    try {
      URI uri = URI.create(url);
      if (uri.getHost() == null || uri.getRawPath() == null) {
        return new DestinoApi("desconocido", "/{ruta}");
      }
      String servicio = uri.getHost();
      if (uri.getPort() != -1) {
        servicio += ":" + uri.getPort();
      }
      // Las insignias tienen identificadores de texto; se oculta el sufijo completo.
      String ruta = ID_INSIGNIA.matcher(uri.getRawPath()).replaceFirst("$1/{id}");
      ruta = Arrays.stream(ruta.split("/", -1))
          .map(segmento -> segmento.isEmpty() || SEGMENTOS_ESTATICOS.contains(segmento)
              ? segmento : "{id}")
          .collect(Collectors.joining("/"));
      return new DestinoApi(servicio, ruta.isEmpty() ? "/" : ruta);
    } catch (IllegalArgumentException e) {
      return new DestinoApi("desconocido", "/{ruta}");
    }
  }

  private record DestinoApi(String servicio, String ruta) {}
}
