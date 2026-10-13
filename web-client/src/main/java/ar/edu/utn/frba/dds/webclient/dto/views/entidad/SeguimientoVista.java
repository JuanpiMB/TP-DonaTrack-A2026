package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import ar.edu.utn.frba.dds.webclient.dto.views.seguimiento.MapaSeguimientoVista;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeguimientoVista {
  private int cantidadEntregas;
  private List<TarjetaSeguimientoVista> tarjetas;
  private MapaSeguimientoVista mapa;
  private List<EntregaConfirmableVista> confirmables;
}
