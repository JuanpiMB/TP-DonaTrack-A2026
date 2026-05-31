package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;
import lombok.Getter;

@Getter
public class MisionHabilDonador extends Mision {

  private int bienesRequeridosPorDonacion;

  public MisionHabilDonador(String titulo, String nombre, String descripcion, Categoria categoria, int objetivoMision, int bienesRequeridosPorDonacion) {
    super(titulo, nombre, descripcion, categoria, objetivoMision);
    this.bienesRequeridosPorDonacion = bienesRequeridosPorDonacion;
  }

  @Override
  public void evaluarConDonacion(Donacion donacion, ProgresoMision progreso) {
    // TODO
  }
}