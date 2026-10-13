package ar.edu.utn.frba.dds.webclient.dto.views.publico;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GaleriaVista {
  private String titulo;
  private List<TarjetaGaleriaVista> tarjetas;
  private List<OpcionFiltroVista> periodos;
  private List<OpcionFiltroVista> entidades;
  private boolean conFiltros;
  private boolean conError;

  public static GaleriaVista conError() {
    return new GaleriaVista(null, List.of(), List.of(), List.of(), false, true);
  }
}
