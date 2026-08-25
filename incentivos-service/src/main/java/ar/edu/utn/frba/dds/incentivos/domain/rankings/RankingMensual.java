package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ranking_mensual")
@IdClass(RankingMensualId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RankingMensual {

  @Id
  private int mes;

  @Id
  private int anio;

  // Utilizo clave primaria compuesta por mes y año
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(
          name = "entrada_ranking",
          joinColumns = {
                  @JoinColumn(name = "ranking_mes", referencedColumnName = "mes"),
                  @JoinColumn(name = "ranking_anio", referencedColumnName = "anio")
          }
  )
  @OrderBy("posicion ASC")
  private List<EntradaRanking> entradas = new ArrayList<>();

  public RankingMensual(
          int mes,
          int anio,
          List<EntradaRanking> entradas
  ) {
    this.mes = mes;
    this.anio = anio;
    this.entradas = entradas;
  }

  public List<EntradaRanking> top3() {
    return entradas.stream()
            .filter(e -> e.getPosicion() <= 3)
            .collect(Collectors.toList());
  }
}