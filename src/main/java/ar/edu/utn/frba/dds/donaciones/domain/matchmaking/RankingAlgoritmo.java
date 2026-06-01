package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public class RankingAlgoritmo {
    @NonNull Algoritmo algoritmo;
    @NonNull private List<NecesidadPuntuada> necesidades;
}
