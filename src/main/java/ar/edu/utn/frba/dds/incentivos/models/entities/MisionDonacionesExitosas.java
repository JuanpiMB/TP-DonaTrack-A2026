package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.Entregada;
import lombok.Getter;

@Getter
public class MisionDonacionesExitosas extends Mision {

  private int donacionesRequeridas;

  public MisionDonacionesExitosas(String titulo, String nombre, String descripcion, Categoria categoria, Insignia insignia, int objetivoMision, int donacionesRequeridas) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.donacionesRequeridas = donacionesRequeridas;
  }

  @Override
  public void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso) {
    if (donacion.getEstado() instanceof Entregada) {
      progreso.setObjetivosActuales(progreso.getObjetivosActuales() + 1);
    }
  }
  
}