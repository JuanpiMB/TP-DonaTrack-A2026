package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.Data;
import lombok.NonNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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

        // Candidatas = las necesidades que puntúan en todos los algoritmos
        Set<UUID> enTodos = resultadosPorAlgoritmo.get(0).stream()
                .map(NecesidadPuntuada::idNecesidad)
                .filter(idNecesidad -> resultadosPorAlgoritmo.stream().skip(1).allMatch(resultados ->
                        resultados.stream().anyMatch(np -> np.idNecesidad().equals(idNecesidad))))
                .collect(Collectors.toSet());

        if (enTodos.isEmpty()) {
            return null;
        }

        // Un ranking por algoritmo, cada uno con sus propios puntajes, para que el admin los compare
        List<RankingAlgoritmo> rankings = IntStream.range(0, algoritmosAUtilizar.size())
                .mapToObj(i -> new RankingAlgoritmo(algoritmosAUtilizar.get(i),
                        resultadosPorAlgoritmo.get(i).stream()
                                .filter(np -> enTodos.contains(np.idNecesidad()))
                                .toList()))
                .toList();
        return new PropuestaAsignacion(donacion, rankings);
    }
}