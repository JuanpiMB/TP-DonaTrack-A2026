package ar.edu.utn.frba.dds.logistica.responses;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record EntregaRecibidaResponse(
    UUID idEntrega,
    LocalDateTime fechaRecepcion,
    Entidad entidad,
    List<Bien> bienes,
    List<String> fotos,
    List<UUID> idsDonaciones) {

  public record Entidad(
      UUID idEntidad,
      String razonSocial,
      String direccion,
      Double latitud,
      Double longitud) {
  }

  public record Bien(String descripcion, Integer cantidad, Double pesoKg) {
  }
}
