package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.*;
import java.util.stream.Collectors;

@Data
public class ProcesoMatchmaking {
    @NonNull private Donacion donacionAsociada;
    private List<RankingAlgoritmo> rankingsGenerados;
    private List<EntidadBeneficiaria> coincidenciasMutuas;
    private boolean requiereRevisionManual;

    public List<EntidadPuntuada> detectarCoincidencias() {
        if (rankingsGenerados.isEmpty()) {
            return new ArrayList<>();
        }

        Set<EntidadBeneficiaria> interseccion = rankingsGenerados.get(0).getEntidades().stream()
                .map(EntidadPuntuada::entidad)
                .collect(Collectors.toSet());

        for (int i = 1; i < rankingsGenerados.size(); i++) {
            Set<EntidadBeneficiaria> actuales = rankingsGenerados.get(i).getEntidades().stream()
                    .map(EntidadPuntuada::entidad)
                    .collect(Collectors.toSet());
            interseccion.retainAll(actuales);
        }

        if (!interseccion.isEmpty()) {
            List<EntidadPuntuada> coincidenciasPuntuadas = new ArrayList<>();

            for (EntidadBeneficiaria entidad : interseccion) {
                double sumaScores = 0.0;

                for (RankingAlgoritmo ranking : rankingsGenerados) {
                    sumaScores += ranking.getEntidades().stream()
                            .filter(ep -> ep.entidad().equals(entidad))
                            .mapToDouble(EntidadPuntuada::score)
                            .findFirst()
                            .orElse(0.0); // Si por algún motivo no está, suma 0
                }

                double scorePromedio = sumaScores / rankingsGenerados.size();
                coincidenciasPuntuadas.add(new EntidadPuntuada(entidad, scorePromedio));
            }

            coincidenciasPuntuadas.sort(Comparator.comparingDouble(EntidadPuntuada::score).reversed());
            return coincidenciasPuntuadas;
        }


        List<EntidadPuntuada> todasLasEntidadesPuntuadas = new ArrayList<>();

        for (RankingAlgoritmo ranking : rankingsGenerados) {
            todasLasEntidadesPuntuadas.addAll(ranking.getEntidades());
        }

        todasLasEntidadesPuntuadas.sort(Comparator.comparingDouble(EntidadPuntuada::score).reversed());

        return todasLasEntidadesPuntuadas;
    }


    public void generarPropuesta() {
        // Si hay coincidencias en todos los algoritmos, sugerimos la primera de ellas.
        // Si no, el administrador tendrá que mirar los rankings por separado.
        if (!coincidenciasMutuas.isEmpty()) {
            this.requiereRevisionManual = true; // El admin debe confirmar la coincidencia
        } else {
            this.requiereRevisionManual = true; // El admin debe elegir manualmente viendo ambos rankings
        }
    }

}
