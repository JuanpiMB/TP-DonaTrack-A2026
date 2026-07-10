package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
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
  public void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso) {
    if (EstadoDonacion.ENTREGADA.equals(donacion.getEstado())) {
      progreso.setObjetivosActuales(progreso.getObjetivosActuales() + 1);
    }
  }
}