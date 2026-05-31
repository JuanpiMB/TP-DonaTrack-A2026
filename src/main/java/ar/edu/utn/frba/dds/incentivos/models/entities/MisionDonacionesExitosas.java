package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;
import lombok.Getter;

@Getter
public class MisionDonacionesExitosas extends Mision {

  private int donacionesRequeridas;

  public MisionDonacionesExitosas(String titulo, String nombre, String descripcion, Categoria categoria, int objetivoMision, int donacionesRequeridas) {
    super(titulo, nombre, descripcion, categoria, objetivoMision);
    this.donacionesRequeridas = donacionesRequeridas;
  }

  @Override
  public void evaluarConDonacion(Donacion donacion, ProgresoMision progreso) {
    // TODO
  }
}