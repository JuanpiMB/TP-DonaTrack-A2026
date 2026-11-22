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
    Lugar deposito,
    List<Parada> paradas) {

  public record Lugar(String nombre, Double latitud, Double longitud) {
  }

  public record Parada(
      UUID idEntrega,
      Integer orden,
      String direccion,
      String entidad,
      String estado,
      Double latitud,
      Double longitud,
      List<Bien> bienes) {
  }

  public record Bien(String descripcion, Integer cantidad) {
  }
}
