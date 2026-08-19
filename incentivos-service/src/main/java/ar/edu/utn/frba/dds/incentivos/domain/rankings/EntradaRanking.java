package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EntradaRanking {
  private int posicion;
  private Long donanteId;
  private String donanteNombre;
  private int cantidadMisionesCumplidas;
  private boolean destacado;
}
