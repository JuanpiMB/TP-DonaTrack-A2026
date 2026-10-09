package ar.edu.utn.frba.dds.webclient.dto.views.donante;

import ar.edu.utn.frba.dds.webclient.dto.views.seguimiento.MapaSeguimientoVista;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SeguimientoDonanteVista {
  private int cantidadDonaciones;
  private List<TarjetaSeguimientoDonanteVista> tarjetas;
  private MapaSeguimientoVista mapa;
}
