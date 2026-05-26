package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;

import java.util.List;


public class ResultadoMatchmaking {

    private List<ResultadoIndividual> resultados;

    public ResultadoMatchmaking(List<ResultadoIndividual> resultados){
        this.resultados = resultados;
    }

    public List<ResultadoIndividual> getResultados(){
        return resultados;
    }

}
