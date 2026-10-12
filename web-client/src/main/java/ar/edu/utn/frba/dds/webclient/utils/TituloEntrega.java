package ar.edu.utn.frba.dds.webclient.utils;

import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import java.util.List;
import java.util.Objects;

public final class TituloEntrega {

  private TituloEntrega() {
  }

  public static String de(EntregaRecibidaDTO entrega) {
    List<EntregaRecibidaDTO.Bien> bienes =
        entrega.getBienes() != null ? entrega.getBienes() : List.of();
    if (bienes.isEmpty()) {
      return "Donación entregada";
    }
    EntregaRecibidaDTO.Bien primero = bienes.get(0);
    String descripcion = Objects.requireNonNullElse(primero.getDescripcion(), "Donación");
    String titulo = primero.getCantidad() != null
        ? primero.getCantidad() + " · " + descripcion
        : descripcion;
    return bienes.size() > 1 ? titulo + " y " + (bienes.size() - 1) + " más" : titulo;
  }
}
