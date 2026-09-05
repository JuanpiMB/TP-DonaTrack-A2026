package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import lombok.Getter;

@Entity
@Table(name = "mision_racha")
@PrimaryKeyJoinColumn(name = "id_mision")
@DiscriminatorValue("RACHA")
@Getter
public class MisionRacha extends Mision {

  @Column(
          name = "meses_requeridos",
          nullable = false
  )
  private int mesesRequeridos;

  protected MisionRacha() {
  }

  public MisionRacha(
          String titulo,
          String nombre,
          String descripcion,
          Categoria categoria,
          Insignia insignia,
          int objetivoMision,
          int mesesRequeridos
  ) {

    super(
            titulo,
            nombre,
            descripcion,
            categoria,
            insignia,
            objetivoMision
    );

    this.mesesRequeridos =
            mesesRequeridos;
  }

  @Override
  public void evaluarConDonacion(
          DonacionAsignadaEventoDTO donacion,
          ProgresoMision progreso
  ) {

    YearMonth mesDonacion =
            mesDeLaDonacion(
                    donacion
            );

    YearMonth ultimo =
            progreso.getUltimoMesRacha();

    if (ultimo == null) {

      progreso.setObjetivosActuales(
              1
      );

    } else if (mesDonacion.equals(ultimo)) {

      return;

    } else if (
            mesDonacion.equals(
                    ultimo.plusMonths(1)
            )
    ) {

      progreso.setObjetivosActuales(
              progreso.getObjetivosActuales()
                      + 1
      );

    } else {

      progreso.setObjetivosActuales(
              1
      );
    }

    progreso.setUltimoMesRacha(
            mesDonacion
    );
  }

  @Override
  public boolean puedePerderProgreso() {
    return true;
  }

  @Override
  public void recalcularSiPierde(
          ProgresoMision progreso,
          LocalDateTime ahora
  ) {

    YearMonth ultimo =
            progreso.getUltimoMesRacha();

    if (ultimo == null) {
      return;
    }

    YearMonth mesActual =
            YearMonth.from(
                    ahora
            );

    if (
            mesActual.isAfter(
                    ultimo.plusMonths(1)
            )
    ) {

      progreso.setObjetivosActuales(
              0
      );

      progreso.setUltimoMesRacha(
              null
      );
    }
  }

  private YearMonth mesDeLaDonacion(
          DonacionAsignadaEventoDTO donacion
  ) {

    if (
            donacion.getFechaEpochMillis()
                    == null
    ) {
      return YearMonth.now();
    }

    return YearMonth.from(
            Instant
                    .ofEpochMilli(
                            donacion.getFechaEpochMillis()
                    )
                    .atZone(
                            ZoneId.systemDefault()
                    )
                    .toLocalDate()
    );
  }
}