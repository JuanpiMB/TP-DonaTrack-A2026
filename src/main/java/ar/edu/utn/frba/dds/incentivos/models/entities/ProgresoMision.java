package ar.edu.utn.frba.dds.incentivos.models.entities;

import lombok.*;

@Data
public class ProgresoMision {

  @NonNull private Mision mision;
  @NonNull private Long donanteId;
  private Double progresoActual = 0.0;
  private int objetivosActuales = 0;

  public boolean estaCompletada() {
    return objetivosActuales >= mision.getObjetivoMision();
  }
}