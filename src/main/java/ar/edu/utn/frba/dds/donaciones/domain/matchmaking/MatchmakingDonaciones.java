package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.List;

public class MatchmakingDonaciones {
    private List<Algoritmo> algoritmosAUtilizar;

    public ResultadoMatchmaking correrAlgoritmos(List<Donacion> donaciones){
        List<ResultadoIndividual>  resultadosTotales = new ArrayList<>();

        for(Donacion donacion : donaciones){

            for(Algoritmo algorimo : algoritmosAUtilizar){
                List<ResultadoIndividual> resultados = algorimo.evaluarDonacion(donacion);

                resultadosTotales.addAll(resultados);

            }
        }

        return new ResultadoMatchmaking(resultadosTotales);
    }
}
