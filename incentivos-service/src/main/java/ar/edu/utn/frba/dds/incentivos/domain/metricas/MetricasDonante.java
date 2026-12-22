package ar.edu.utn.frba.dds.incentivos.domain.metricas;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "metricas_donante")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MetricasDonante {

  /*
   * PK técnica de MetricasDonante.
   *
   * Tiene exactamente el mismo valor que el ID
   * del Donante asociado.
   */
  @Id
  @Column(
          name = "donante_id",
          nullable = false
  )
  private UUID donanteId;

  /*
   * Relación 1 a 1 definida en el DCL.
   *
   * @MapsId indica que la FK donante_id es también
   * la PK de esta entidad.
   */
  @MapsId
  @OneToOne(fetch = FetchType.EAGER)
  @JoinColumn(
          name = "donante_id",
          nullable = false
  )
  private Donante donante;

  @Column(
          name = "total_historico",
          nullable = false
  )
  private int totalHistorico;

  @Column(
          name = "total_periodo_actual",
          nullable = false
  )
  private int totalPeriodoActual;

  @Column(
          name = "organizaciones_ayudadas",
          nullable = false
  )
  private int organizacionesAyudadas;

  @Column(
          name = "posicion_ranking",
          nullable = false
  )
  private int posicionRanking;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(
          name = "metricas_por_periodo",
          joinColumns = @JoinColumn(
                  name = "donante_id"
          )
  )
  @OrderBy("anio ASC, mes ASC")
  private List<MetricaPorPeriodo> historicoPorPeriodo =
          new ArrayList<>();

  public MetricasDonante(
          Donante donante,
          int totalHistorico,
          int totalPeriodoActual,
          int organizacionesAyudadas,
          int posicionRanking,
          List<MetricaPorPeriodo> historicoPorPeriodo
  ) {

    if (donante == null) {
      throw new IllegalArgumentException(
              "El donante no puede ser null"
      );
    }

    this.donante = donante;

    /*
     * Es el mismo identificador porque usamos
     * una PK compartida mediante @MapsId.
     */
    this.donanteId = donante.getId();

    this.totalHistorico = totalHistorico;
    this.totalPeriodoActual = totalPeriodoActual;
    this.organizacionesAyudadas =
            organizacionesAyudadas;
    this.posicionRanking =
            posicionRanking;

    this.historicoPorPeriodo =
            historicoPorPeriodo != null
                    ? new ArrayList<>(
                    historicoPorPeriodo
            )
                    : new ArrayList<>();
  }

  public void actualizar(
          int totalHistorico,
          int totalPeriodoActual,
          int organizacionesAyudadas,
          int posicionRanking,
          List<MetricaPorPeriodo> historicoPorPeriodo
  ) {

    this.totalHistorico = totalHistorico;
    this.totalPeriodoActual = totalPeriodoActual;
    this.organizacionesAyudadas =
            organizacionesAyudadas;
    this.posicionRanking =
            posicionRanking;

    this.historicoPorPeriodo.clear();

    if (historicoPorPeriodo != null) {
      this.historicoPorPeriodo.addAll(
              historicoPorPeriodo
      );
    }
  }
}