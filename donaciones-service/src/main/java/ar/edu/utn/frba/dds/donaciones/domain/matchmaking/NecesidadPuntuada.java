package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import java.util.UUID;

public record NecesidadPuntuada(
        UUID idNecesidad,
        UUID idEntidad, // Agregamos el ID de la entidad para facilitar la validación
        double score
) implements Comparable<NecesidadPuntuada> {

    @Override
    public int compareTo(NecesidadPuntuada otra) {
        return Double.compare(otra.score, this.score);
    }
}