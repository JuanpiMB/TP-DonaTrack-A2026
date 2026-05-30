package ar.edu.utn.frba.dds.incentivos.models.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MetricaPorPeriodo {

  private int mes;
  private int anio;
  private int totalDonaciones;
  private int totalBienes;
  
}