package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import lombok.Getter;

@Getter
public class MisionHabilDonador extends Mision {

  private int bienesRequeridosPorDonacion;

  public MisionHabilDonador(
          String titulo,
          String nombre,
          String descripcion,
          Categoria categoria,
          Insignia insignia,
          int objetivoMision,
          int bienesRequeridosPorDonacion
  ) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.bienesRequeridosPorDonacion = bienesRequeridosPorDonacion;
  }

  @Override
  public void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso) {
    BienADonar bienADonar = donacion.getBienADonar();

    if (bienADonar == null || bienADonar.getCantidad() == null) {
      return;
    }

    int totalBienes = bienADonar.getCantidad();

    if (totalBienes > bienesRequeridosPorDonacion) {
      progreso.setObjetivosActuales(progreso.getObjetivosActuales() + 1);
    }
  }
}