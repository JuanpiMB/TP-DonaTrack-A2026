package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import lombok.Getter;

@Getter
public class MisionHabilDonador extends Mision {

  private int bienesRequeridosPorDonacion;

  public MisionHabilDonador(String titulo, String nombre, String descripcion, Categoria categoria, Insignia insignia, int objetivoMision, int bienesRequeridosPorDonacion) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.bienesRequeridosPorDonacion = bienesRequeridosPorDonacion;
  }

  @Override
  public void evaluarConDonacion(Donacion donacion, ProgresoMision progreso) {
    int totalBienes = donacion.getBienesDonados().stream()
            .mapToInt(item -> item.getCantidad())
            .sum();

    if (totalBienes > bienesRequeridosPorDonacion) {
      progreso.setObjetivosActuales(progreso.getObjetivosActuales() + 1);
    }
  }
}