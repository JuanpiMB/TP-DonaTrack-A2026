package ar.edu.utn.frba.dds.logistica.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CallbackPlanificacionRequest(
    @JsonProperty("event_id") String eventId,
    @JsonProperty("event_type") String eventType,
    @JsonProperty("request_id") String requestId,
    String timestamp,
    Datos data,
    Error error
) {

  public static final String EVENTO_COMPLETADO = "routing.completed";
  public static final String EVENTO_FALLIDO = "routing.failed";

  public boolean esFallo() {
    return EVENTO_FALLIDO.equals(eventType);
  }

  public boolean tieneNoAsignadas() {
    return data != null && data.unassignedDeliveries() != null
        && !data.unassignedDeliveries().isEmpty();
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Datos(List<Route> routes, List<UnassignedDelivery> unassignedDeliveries) {
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Route(
      String truckId,
      String assignedRouteId,
      String estimatedStartTime,
      String estimatedEndTime,
      Double totalDistanceKm,
      Integer totalDurationMins,
      List<Stop> stops
  ) {
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Stop(Integer stopNumber, String deliveryCode, String estimatedArrivalTime) {
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record UnassignedDelivery(String deliveryCode, String reason) {
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Error(String code, String message) {
  }
}
