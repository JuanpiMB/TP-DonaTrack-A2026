package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RankingMensual {

  private String mes;
  private List<EntradaRanking> entradas;
}
