package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RankingMensual {

  private int mes;
  private int anio;
  private List<EntradaRanking> entradas;

  public List<EntradaRanking> top3() {
    return entradas.stream()
        .filter(e -> e.getPosicion() <= 3)
        .collect(Collectors.toList());
  }
}