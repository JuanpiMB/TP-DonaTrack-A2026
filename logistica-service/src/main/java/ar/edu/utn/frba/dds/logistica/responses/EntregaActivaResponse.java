package ar.edu.utn.frba.dds.logistica.responses;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record EntregaActivaResponse(
    UUID idEntrega,
    Integer orden,
    List<Bien> bienes,
    Destino destino,
    Camion camion,
    Posicion posicion,
    List<Posicion> recorrido,
    Origen origen) {

  public record Bien(String descripcion, Integer cantidad) {
  }

  public record Destino(
      UUID idEntidad,
      String razonSocial,
      String direccion,
      Double latitud,
      Double longitud) {
  }

  public record Camion(UUID idCamion, String patente) {
  }

  public record Posicion(Double latitud, Double longitud, LocalDateTime hora) {
  }

  public record Origen(String nombre, Double latitud, Double longitud) {
  }
}
