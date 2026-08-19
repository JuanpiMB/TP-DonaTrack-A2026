package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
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
  public void evaluarConDonacion(DonacionAsignadaEventoDTO donacion, ProgresoMision progreso) {
    if (donacion.getCantidad() == null) {
      return;
    }

    int totalBienes = donacion.getCantidad();

    if (totalBienes > bienesRequeridosPorDonacion) {
      progreso.setObjetivosActuales(progreso.getObjetivosActuales() + 1);
    }
  }
}
