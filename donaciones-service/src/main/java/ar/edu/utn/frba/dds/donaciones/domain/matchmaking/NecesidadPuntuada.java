package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;

public record NecesidadPuntuada(
        Necesidad necesidad,
        double score
) implements Comparable<NecesidadPuntuada> {

    @Override
    public int compareTo(NecesidadPuntuada otra) {
        return Double.compare(otra.score, this.score);
    }
}
