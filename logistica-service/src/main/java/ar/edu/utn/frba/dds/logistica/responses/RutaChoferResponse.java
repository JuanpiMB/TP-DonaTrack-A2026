package ar.edu.utn.frba.dds.logistica.responses;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// Lo que ve el chofer de su recorrido: las paradas en el orden en que tiene que hacerlas
public record RutaChoferResponse(
    UUID idRuta,
    LocalDate fecha,
    String estado,
    String patente,
    List<Parada> paradas) {

  public record Parada(
      Integer orden,
      String direccion,
      String entidad,
      String estado,
      List<Bien> bienes) {
  }

  public record Bien(String descripcion, Integer cantidad) {
  }
}
