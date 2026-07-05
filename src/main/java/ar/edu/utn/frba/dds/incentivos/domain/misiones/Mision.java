package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import java.time.LocalDateTime;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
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
