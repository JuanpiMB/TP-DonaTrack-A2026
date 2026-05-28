package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;

public record EntidadPuntuada(EntidadBeneficiaria entidad, double score) implements Comparable<EntidadPuntuada> {

    @Override
    public int compareTo(EntidadPuntuada otra) {
        return Double.compare(otra.score(), this.score());
    }
}
