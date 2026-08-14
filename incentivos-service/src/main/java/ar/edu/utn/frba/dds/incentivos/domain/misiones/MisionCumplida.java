package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class MisionCumplida {

  private final Mision mision;
  private final Long donanteId;
  private final LocalDateTime fechaCumplimiento;

  public MisionCumplida(Mision mision, Long donanteId) {
    this.mision = mision;
    this.donanteId = donanteId;
    this.fechaCumplimiento = LocalDateTime.now();
  }

}
