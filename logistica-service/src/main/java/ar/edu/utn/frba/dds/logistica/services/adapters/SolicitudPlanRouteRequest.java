package ar.edu.utn.frba.dds.logistica.services.adapters;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record SolicitudPlanRouteRequest(
    String requestId,
    TimeWindow timeWindow,
    Warehouse warehouse,
    List<Delivery> deliveries,
    List<Truck> trucks
) {

  public record TimeWindow(String start, String end) {
  }

  public record Warehouse(Double latitude, Double longitude, String address) {
  }

  public record Delivery(
      String deliveryCode,
      Double latitude,
      Double longitude,
      String address,
      @JsonProperty("WeightKg") Double weightKg,
      @JsonProperty("VolumeM3") Double volumeM3
  ) {
  }

  public record Truck(String truckId, Double weightCapacityKg, Double volumeCapacityM3) {
  }
}
