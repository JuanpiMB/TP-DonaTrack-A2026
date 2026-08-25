package ar.edu.utn.frba.dds.incentivos.domain.metricas;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "metricas_donante")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class MetricasDonante {

  @Id
  @Column(name = "donante_id")
  private UUID donanteId;

  @Column(nullable = false)
  private int totalHistorico;

  @Column(nullable = false)
  private int totalPeriodoActual;

  @Column(nullable = false)
  private int organizacionesAyudadas;

  @Column(nullable = false)
  private int posicionRanking;

  @ElementCollection
  @CollectionTable(
          name = "metricas_por_periodo",
          joinColumns = @JoinColumn(name = "donante_id")
  )
  private List<MetricaPorPeriodo> historicoPorPeriodo;
}