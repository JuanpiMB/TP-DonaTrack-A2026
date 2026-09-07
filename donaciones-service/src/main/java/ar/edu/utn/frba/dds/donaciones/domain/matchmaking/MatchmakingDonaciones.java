package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.CompatibilidadSemantica;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.Data;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class MatchmakingDonaciones {
    @NonNull private List<Algoritmo> algoritmosAUtilizar;
    @NonNull private List<Necesidad> necesidades;
    @NonNull private List<EntidadBeneficiaria> entidades;

    public PropuestaAsignacion procesarDonacion(DonacionResultante donacion) {

        List<Necesidad> necesidadesCompatibles = necesidades.stream()
                .filter(n -> n.getSubcategoria() != null
                        && donacion.getSubcategoria() != null
                        && n.getSubcategoria().equals(donacion.getSubcategoria()))
                .toList();

        if (necesidadesCompatibles.isEmpty() || algoritmosAUtilizar.isEmpty()) {
            return null;
        }

        List<List<NecesidadPuntuada>> resultadosPorAlgoritmo = algoritmosAUtilizar.stream()
                .map(algoritmo -> algoritmo.evaluarDonacion(donacion, necesidadesCompatibles, entidades))
                .toList();

        List<NecesidadPuntuada> base = resultadosPorAlgoritmo.get(0);
        List<NecesidadPuntuada> rankingInterseccion = base.stream()
                .filter(necesidadBase ->
                        resultadosPorAlgoritmo.stream().skip(1).allMatch(listaResultados ->
                                listaResultados.stream().anyMatch(np -> np.idNecesidad().equals(necesidadBase.idNecesidad()))
                        )
                )
                .collect(Collectors.toList());

        if (rankingInterseccion.isEmpty()) {
            return null;
        }

        RankingAlgoritmo rankingFinal = new RankingAlgoritmo(new CompatibilidadSemantica(), rankingInterseccion);
        return new PropuestaAsignacion(donacion, List.of(rankingFinal));
    }
}