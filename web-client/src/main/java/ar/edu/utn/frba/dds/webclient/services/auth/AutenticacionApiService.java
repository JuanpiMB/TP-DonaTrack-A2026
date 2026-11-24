package ar.edu.utn.frba.dds.webclient.services.auth;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.ChoferDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.CuentaCreadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.ApiRespuesta;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.CuentaGoogleNuevaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CuentaNuevaDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class AutenticacionApiService {

  private static final Logger log = LoggerFactory.getLogger(AutenticacionApiService.class);

  private final WebClient webClient;
  private final WebApiCallerService webApiCallerService;
  private final String autenticacionServiceUrl;

  public AutenticacionApiService(
      WebApiCallerService webApiCallerService,
      @Value("${autenticacion.service.url}") String autenticacionServiceUrl) {
    this.webClient = WebClient.builder().build();
    this.webApiCallerService = webApiCallerService;
    this.autenticacionServiceUrl = autenticacionServiceUrl;
  }

  public TokensDTO ingresar(String correo, String clave) {
    return pedirTokens(autenticacionServiceUrl + "/auth", Map.of("correo", correo, "clave", clave));
  }

  public TokensDTO registrar(CuentaNuevaDTO cuenta) {
    return pedirTokens(autenticacionServiceUrl + "/auth/registro", cuenta);
  }

  public TokensDTO ingresarConGoogle(String idToken) {
    return pedirTokens(autenticacionServiceUrl + "/auth/google", Map.of("idToken", idToken));
  }

  public TokensDTO registrarConGoogle(CuentaGoogleNuevaDTO cuenta) {
    return pedirTokens(autenticacionServiceUrl + "/auth/google/registro", cuenta);
  }

  public void vincularDominio(String token, UUID idDominio) {
    String url = autenticacionServiceUrl + "/auth/usuario/dominio";
    ejecutar(url, () -> webClient
        .patch()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .bodyValue(Map.of("idDominio", idDominio))
        .retrieve()
        .toBodilessEntity()
        .block());
  }

  public void borrarCuenta(String token) {
    String url = autenticacionServiceUrl + "/auth/usuario";
    ejecutar(url, () -> webClient
        .delete()
        .uri(url)
        .header("Authorization", "Bearer " + token)
        .retrieve()
        .toBodilessEntity()
        .block());
  }

  public List<ChoferDTO> obtenerChoferes() {
    return webApiCallerService.getList(autenticacionServiceUrl + "/auth/admin/choferes", ChoferDTO.class);
  }

  public CuentaCreadaDTO crearChofer(UUID idCamion, String nombre, String correo) {
    return webApiCallerService.post(autenticacionServiceUrl + "/auth/admin/choferes",
        Map.of("idCamion", idCamion, "nombre", nombre, "correo", correo), CuentaCreadaDTO.class);
  }

  public void cambiarNombre(String nombre) {
    webApiCallerService.patch(autenticacionServiceUrl + "/auth/usuario/nombre",
        Map.of("nombre", nombre), Void.class);
  }

  public void cambiarClave(String claveActual, String claveNueva) {
    webApiCallerService.patch(autenticacionServiceUrl + "/auth/usuario/clave",
        Map.of("claveActual", claveActual, "claveNueva", claveNueva), Void.class);
  }

  public void pedirRecuperacionClave(String correo) {
    enviarSinSesion(autenticacionServiceUrl + "/auth/clave/recuperacion",
        Map.of("correo", correo));
  }

  public void restablecerClave(String token, String claveNueva) {
    enviarSinSesion(autenticacionServiceUrl + "/auth/clave/restablecimiento",
        Map.of("token", token, "claveNueva", claveNueva));
  }

  private void enviarSinSesion(String url, Object cuerpo) {
    ejecutar(url, () -> webClient
        .post()
        .uri(url)
        .bodyValue(cuerpo)
        .retrieve()
        .toBodilessEntity()
        .block());
  }

  private TokensDTO pedirTokens(String url, Object cuerpo) {
    ApiRespuesta<TokensDTO> respuesta = ejecutar(url, () -> webClient
        .post()
        .uri(url)
        .bodyValue(cuerpo)
        .retrieve()
        .bodyToMono(new ParameterizedTypeReference<ApiRespuesta<TokensDTO>>() {})
        .block());
    return respuesta != null ? respuesta.getData() : null;
  }

  private <R> R ejecutar(String url, Supplier<R> llamada) {
    try {
      return llamada.get();
    } catch (WebClientResponseException e) {
      log.error("La API respondió {} en {}", e.getStatusCode(), url);
      throw new ServicioException("Error en llamada al API: " + e.getStatusCode(), e);
    } catch (Exception e) {
      log.error("No se pudo completar la llamada a Autenticación. tipo={}", e.getClass().getSimpleName());
      throw new ServicioException("Error de conexión con el servicio: " + e.getMessage(), e);
    }
  }
}
