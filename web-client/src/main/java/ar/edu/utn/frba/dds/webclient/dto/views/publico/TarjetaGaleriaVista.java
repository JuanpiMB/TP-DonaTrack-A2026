package ar.edu.utn.frba.dds.webclient.dto.views.publico;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TarjetaGaleriaVista {
  private String titulo;
  private String entidad;
  private String direccion;
  private LocalDateTime fechaRecepcion;
  private List<Foto> fotos;

  public record Foto(String url, String alt) {
  }
}
