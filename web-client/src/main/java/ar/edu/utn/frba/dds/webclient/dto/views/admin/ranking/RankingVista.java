package ar.edu.utn.frba.dds.webclient.dto.views.admin.ranking;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RankingVista {
    private List<PeriodoRankingVista> periodos;
    private String titulo;
    private List<EntradaRankingVista> entradas;
    private List<EntradaRankingVista> barras;
}
