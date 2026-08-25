package ar.edu.utn.frba.dds.incentivos.domain.metricas;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class MetricaPorPeriodo {

  @Column(nullable = false)
  private int mes;

  @Column(nullable = false)
  private int anio;

  @Column(nullable = false)
  private int totalDonaciones;

  @Column(nullable = false)
  private int totalBienes;
}