package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TarjetaSeguimientoVista {
  private String idCamion;
  private String patente;
  private String actualizadaA;
  private List<Bien> bienes;

  @Data
  @AllArgsConstructor
  public static class Bien {
    private String descripcion;
    private Integer cantidad;
  }
}
