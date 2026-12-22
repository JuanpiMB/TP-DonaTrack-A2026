package ar.edu.utn.frba.dds.donaciones.clients;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

// Las cuentas las crea el admin, así que se reenvía su mismo token: autenticacion-service
// solo deja crear cuentas ajenas con rol ADMIN
@Component
public class AutenticacionClient {

  private final RestClient restClient;

  public AutenticacionClient(@Value("${autenticacion.service.url}") String autenticacionServiceUrl) {
    this.restClient = RestClient.builder().baseUrl(autenticacionServiceUrl).build();
  }

  public CuentaCreada crearCuentaDonante(String correo, String nombre, String tipoDonante,
                                         UUID idDonante) {
    return crearCuentaDonante(correo, nombre, tipoDonante, idDonante, tokenDelPedido());
  }

  public CuentaCreada crearCuentaDonante(String correo, String nombre, String tipoDonante,
                                         UUID idDonante, String autorizacion) {
    try {
      Respuesta respuesta = restClient.post()
          .uri("/auth/admin/cuentas")
          .header(HttpHeaders.AUTHORIZATION, autorizacion)
          .body(Map.of(
              "correo", correo,
              "nombre", nombre,
              "tipoDonante", tipoDonante,
              "idDominio", idDonante))
          .retrieve()
          .body(Respuesta.class);
      return respuesta.data();
    } catch (HttpClientErrorException.Conflict e) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          "Ya existe una cuenta con el correo " + correo);
    } catch (RestClientException e) {
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "No se pudo crear la cuenta en el servicio de autenticación", e);
    }
  }

  private static String tokenDelPedido() {
    HttpServletRequest pedido =
        ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    return pedido.getHeader(HttpHeaders.AUTHORIZATION);
  }

  public record CuentaCreada(UUID idCuenta, String claveTemporal) {
  }

  private record Respuesta(CuentaCreada data) {
  }
}
