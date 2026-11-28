package ar.edu.utn.frba.dds.logistica.responses;

import java.util.UUID;

// Una donación asignada que sigue pendiente y por qué todavía no tiene ruta
public record DonacionSinRutaResponse(
    UUID idDonacion,
    String descripcion,
    Integer cantidad,
    String entidad,
    String direccion,
    String motivo) {
}
