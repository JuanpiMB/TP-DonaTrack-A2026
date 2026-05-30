package ar.edu.utn.frba.dds.incentivos.models.entities;

import io.micrometer.common.lang.NonNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ProgresoMision {

  @NonNull private Mision mision;
  @NonNull
  private String donanteId;
  private Double progresoActual = 0.0;
  private int objetivosActuales = 0;

  public boolean estaCompletada() {
    return objetivosActuales >= mision.getObjetivoMision();
  }
}