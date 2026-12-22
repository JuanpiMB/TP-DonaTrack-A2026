package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.rankings.EntradaRanking;
import ar.edu.utn.frba.dds.incentivos.domain.rankings.RankingMensual;
import java.util.List;
import java.util.UUID;

public record RankingMensualResponse(
    int mes,
    int anio,
    List<EntradaRankingResponse> entradas
) {

  public static RankingMensualResponse from(RankingMensual rankingMensual) {

    List<EntradaRankingResponse> entradas = rankingMensual.getEntradas()
        .stream()
        .map(EntradaRankingResponse::from)
        .toList();

    return new RankingMensualResponse(
        rankingMensual.getMes(),
        rankingMensual.getAnio(),
        entradas
    );
  }

  public record EntradaRankingResponse(
      int posicion,
      UUID donanteId,
      int cantidadMisionesCumplidas,
      boolean destacado
  ) {

    public static EntradaRankingResponse from(EntradaRanking entrada) {
      return new EntradaRankingResponse(
          entrada.getPosicion(),
          entrada.getDonante().getId(),
          entrada.getCantidadMisionesCumplidas(),
          entrada.isDestacado()
      );
    }
  }
}
