package ar.edu.utn.frba.dds.webclient.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImpactoDTO {
  private long bienesEntregados;
  private long entidadesAlcanzadas;
  private Integer porcentajeConFoto;
  private int cantidadEntregas;
  private List<DestacadaDTO> destacadas;
  private boolean conError;
}
