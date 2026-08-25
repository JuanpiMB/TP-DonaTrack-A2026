package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;

@Entity
@DiscriminatorValue("DONACIONES_EXITOSAS")
@Getter
public class MisionDonacionesExitosas extends Mision {

  @Column(name = "donaciones_requeridas")
  private int donacionesRequeridas;

  protected MisionDonacionesExitosas() {
  }

  public MisionDonacionesExitosas(
          String titulo,
          String nombre,
          String descripcion,
          Categoria categoria,
          Insignia insignia,
          int objetivoMision,
          int donacionesRequeridas
  ) {
    super(
            titulo,
            nombre,
            descripcion,
            categoria,
            insignia,
            objetivoMision
    );
    this.donacionesRequeridas = donacionesRequeridas;
  }

  @Override
  public void evaluarConDonacion(
          DonacionAsignadaEventoDTO donacion,
          ProgresoMision progreso
  ) {
    if ("ENTREGADA".equals(donacion.getEstado())) {
      progreso.setObjetivosActuales(
              progreso.getObjetivosActuales() + 1
      );
    }
  }
}