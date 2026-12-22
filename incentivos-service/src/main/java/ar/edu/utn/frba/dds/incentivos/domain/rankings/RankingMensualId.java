package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import java.io.Serializable;
import java.util.Objects;

public class RankingMensualId implements Serializable {

    private int mes;
    private int anio;

    public RankingMensualId() {
    }

    public RankingMensualId(
            int mes,
            int anio
    ) {
        this.mes = mes;
        this.anio = anio;
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (
                objeto == null
                        || getClass() != objeto.getClass()
        ) {
            return false;
        }

        RankingMensualId otro =
                (RankingMensualId) objeto;

        return mes == otro.mes
                && anio == otro.anio;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                mes,
                anio
        );
    }
}