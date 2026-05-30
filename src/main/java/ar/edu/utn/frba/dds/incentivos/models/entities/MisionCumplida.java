package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class MisionCumplida {

  private final Mision mision;
  private final String donanteId;
  private final LocalDateTime fechaCumplimiento;

  public MisionCumplida(Mision mision, String donanteId) {
    this.mision = mision;
    this.donanteId = donanteId;
    this.fechaCumplimiento = LocalDateTime.now();
  }

}
