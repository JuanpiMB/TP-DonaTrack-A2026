package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.logistica.domain.planificacion.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.domain.planificacion.LotePlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.requests.CallbackPlanificacionRequest;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificacionNoEnviadaException;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificadorDeRutasPort;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeneradorDeRutasAdapter implements PlanificadorDeRutasPort {

  @Value("${route-generator.maximo-camiones-por-pedido}")
  private int maximoCamionesPorPedido;

  @Value("${route-generator.base-url}")
  private String baseUrl;

  @Value("${route-generator.api-key}")
  private String apiKey;

  @Value("${route-generator.warehouse.latitude}")
  private String warehouseLatitude;

  @Value("${route-generator.warehouse.longitude}")
  private String warehouseLongitude;

  @Value("${route-generator.warehouse.address}")
  private String warehouseAddress;

  @Value("${route-generator.franja-horaria.desde}")
  private String franjaHorariaDesde;

  @Value("${route-generator.franja-horaria.hasta}")
  private String franjaHorariaHasta;

  private final ObjectMapper objectMapper;

  private final HttpClient httpClient = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(5))
      .version(HttpClient.Version.HTTP_1_1)
      .build();

  public GeneradorDeRutasAdapter(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public String solicitarPlanificacion(LotePlanificacion lote) {
    if (!tieneDatosCompletos(lote)) {
      throw new PlanificacionNoEnviadaException(
          "Hay entregas sin ubicacion/peso/volumen, no se envia el pedido");
    }

    String requestId = UUID.randomUUID().toString();
    try {
      enviarSolicitud(construirSolicitud(lote, requestId));
      return requestId;
    } catch (Exception e) {
      throw new PlanificacionNoEnviadaException(
          "Fallo la solicitud al planificador externo: " + e.getMessage(), e);
    }
  }

  @Override
  public Optional<CallbackPlanificacionRequest> consultarResultado(String requestId) {
    EstadoPedido pedido;
    try {
      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(baseUrl + "/plan-route/" + requestId))
          .header("Authorization", "Bearer " + apiKey)
          .timeout(Duration.ofSeconds(10))
          .GET()
          .build();

      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() != 200) {
        throw new IllegalStateException("El planificador respondio " + response.statusCode());
      }
      pedido = objectMapper.readValue(response.body(), EstadoPedido.class);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Se interrumpio la consulta al planificador externo", e);
    } catch (IOException e) {
      throw new IllegalStateException(
          "Fallo la consulta al planificador externo: " + e.getMessage(), e);
    }

    if ("COMPLETED".equals(pedido.status())) {
      return Optional.of(new CallbackPlanificacionRequest(null,
          CallbackPlanificacionRequest.EVENTO_COMPLETADO, requestId, null, pedido.result(), null));
    }
    if ("FAILED".equals(pedido.status())) {
      return Optional.of(new CallbackPlanificacionRequest(null,
          CallbackPlanificacionRequest.EVENTO_FALLIDO, requestId, null, null, pedido.error()));
    }
    return Optional.empty();
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  private record EstadoPedido(String status,
                              CallbackPlanificacionRequest.Datos result,
                              CallbackPlanificacionRequest.Error error) {
  }

  private boolean tieneDatosCompletos(LotePlanificacion lote) {
    return lote.entregas().stream().allMatch(entrega ->
        entrega.latitud() != null && entrega.longitud() != null
            && entrega.pesoKg() != null && entrega.volumenM3() != null);
  }

  private SolicitudPlanRouteRequest construirSolicitud(LotePlanificacion lote, String requestId) {
    String desde = lote.fechaJornada() + "T" + franjaHorariaDesde + ":00Z";
    String hasta = lote.fechaJornada() + "T" + franjaHorariaHasta + ":00Z";

    List<SolicitudPlanRouteRequest.Delivery> deliveries = lote.entregas().stream()
        .map(this::aDelivery)
        .toList();

    List<SolicitudPlanRouteRequest.Truck> trucks = lote.camiones().stream()
        .limit(maximoCamionesPorPedido)
        .map(this::aTruck)
        .toList();

    SolicitudPlanRouteRequest.Warehouse warehouse = new SolicitudPlanRouteRequest.Warehouse(
        Double.valueOf(warehouseLatitude), Double.valueOf(warehouseLongitude), warehouseAddress);

    return new SolicitudPlanRouteRequest(requestId,
        new SolicitudPlanRouteRequest.TimeWindow(desde, hasta), warehouse, deliveries, trucks);
  }

  private SolicitudPlanRouteRequest.Delivery aDelivery(EntregaPlanificable entrega) {
    return new SolicitudPlanRouteRequest.Delivery(
        entrega.idDonacion().toString(), entrega.latitud(), entrega.longitud(),
        entrega.direccionDestino(), entrega.pesoKg(), entrega.volumenM3());
  }

  private SolicitudPlanRouteRequest.Truck aTruck(Camion camion) {
    return new SolicitudPlanRouteRequest.Truck(
        camion.getIdCamion().toString(), camion.getCapacidadCargaKG(), camion.getCapacidadVolumenM3());
  }

  private void enviarSolicitud(SolicitudPlanRouteRequest solicitud) throws Exception {
    String json = objectMapper.writeValueAsString(solicitud);

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/plan-route"))
        .header("Content-Type", "application/json")
        .header("Authorization", "Bearer " + apiKey)
        .POST(HttpRequest.BodyPublishers.ofString(json))
        .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 202) {
      throw new IllegalStateException("El planificador respondio " + response.statusCode()
          + ": " + response.body());
    }
  }
}
