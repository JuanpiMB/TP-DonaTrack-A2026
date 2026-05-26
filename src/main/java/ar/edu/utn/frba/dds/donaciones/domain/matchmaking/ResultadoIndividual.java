package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;

public class ResultadoIndividual {
    private EntidadBeneficiaria entidad;
    private double score;
    private String nombreAlgoritmo;

    public ResultadoIndividual (EntidadBeneficiaria entidad, double score, String nombreAlgorimo){
        this.entidad = entidad;
        this.score = score;
        this.nombreAlgoritmo = nombreAlgoritmo;
    }

    