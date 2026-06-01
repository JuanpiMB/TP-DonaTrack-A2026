package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.time.LocalDateTime;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public abstract class Mision {

  private String titulo;
  private String nombre;
  private String descripcion;
  private Categoria categoria;
  private Insignia insignia;
  private int objetivoMision;

  public abstract void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso);

  public boolean puedePerderProgreso() {
    return false;
  }

  public void recalcularSiPierde(ProgresoMision progreso, LocalDateTime ahora) {
  }

}
