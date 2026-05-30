package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;
import java.util.Set;
import lombok.Getter;

@Getter
public class MisionCompletitud extends Mision {

  private Set<Categoria> categoriasObjetivo;

  public MisionCompletitud(String titulo, String nombre, String descripcion, Categoria categoria, int objetivoMision, Set<Categoria> categoriasObjetivo) {
    super(titulo, nombre, descripcion, categoria, objetivoMision);
    this.categoriasObjetivo = categoriasObjetivo;
  }

  @Override
  public void evaluarConDonacion(Donacion donacion, ProgresoMision progreso) {
    // TODO
  }
}