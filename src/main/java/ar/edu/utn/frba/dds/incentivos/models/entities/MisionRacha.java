package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import java.time.LocalDateTime;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import lombok.Getter;

@Getter
public class MisionRacha extends Mision {

  private int mesesRequeridos;

  public MisionRacha(String titulo, String nombre, String descripcion, Categoria categoria, Insignia insignia, int objetivoMision, int mesesRequeridos) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.mesesRequeridos = mesesRequeridos;
  }

  @Override
  public void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso) {
    // TODO
  }

  @Override
  public boolean puedePerderProgreso() {
    return true;
  }

  @Override
  public void recalcularSiPierde(ProgresoMision progreso, LocalDateTime ahora) {
    // TODO
  }

}