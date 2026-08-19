package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import lombok.Getter;

@Getter
public class MisionDonacionesExitosas extends Mision {

  private int donacionesRequeridas;

  public MisionDonacionesExitosas(
          String titulo,
          String nombre,
          String descripcion,
          Categoria categoria,
          Insignia insignia,
          int objetivoMision,
          int donacionesRequeridas
  ) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.donacionesRequeridas = donacionesRequeridas;
  }

  @Override
  public void evaluarConDonacion(DonacionAsignadaEventoDTO donacion, ProgresoMision progreso) {
    if ("ENTREGADA".equals(donacion.getEstado())) {
      progreso.setObjetivosActuales(progreso.getObjetivosActuales() + 1);
    }
  }
}
