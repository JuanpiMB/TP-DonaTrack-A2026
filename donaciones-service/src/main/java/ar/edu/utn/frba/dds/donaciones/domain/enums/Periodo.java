package ar.edu.utn.frba.dds.donaciones.domain.enums;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public enum Periodo {
  DIARIO,
  SEMANAL,
  MENSUAL,
  ANUAL;

  // Períodos de calendario: la semana arranca el lunes; el mes y el año, el día 1
  public LocalDate inicioDe(LocalDate fecha) {
    return switch (this) {
      case DIARIO -> fecha;
      case SEMANAL -> fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
      case MENSUAL -> fecha.withDayOfMonth(1);
      case ANUAL -> fecha.withDayOfYear(1);
    };
  }
}
