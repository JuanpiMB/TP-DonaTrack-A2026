package ar.edu.utn.frba.dds.webclient.dto.views.donante;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TarjetaSeguimientoDonanteVista {
  private String idCamion;
  private String patente;
  private String bien;
  private String entidad;
  private String actualizadaA;
}
