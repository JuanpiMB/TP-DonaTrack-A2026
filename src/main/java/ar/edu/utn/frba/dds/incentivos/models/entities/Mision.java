package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public abstract class Mision {

  private String titulo;
  private String nombre;
  private String descripcion;
  private Categoria categoria;
  private int objetivoMision;

  public abstract void evaluarConDonacion(Donacion donacion, ProgresoMision progreso);

  public boolean puedePerderProgreso() {
    return false;
  }

  public void recalcularSiPierde(ProgresoMision progreso, LocalDateTime ahora) {
  }

}
