package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
public class MatchmakingDonaciones {

    private List<Algoritmo> algoritmosAUtilizar;
    private Donacion donacion;
    private List<EntidadBeneficiaria> todasEntidades;

    public ProcesoMatchmaking correrAlgoritmos(Donacion donacion){
        ProcesoMatchmaking proceso = new ProcesoMatchmaking(donacion);

        for(Algoritmo algoritmo : algoritmosAUtilizar){
            List<EntidadPuntuada> resultados = algoritmo.evaluarDonacion(donacion, todasEntidades);
            proceso.getRankings().add(new RankingAlgoritmo(algoritmo, resultados));
        }

        List<EntidadBeneficiaria> coincidencias = proceso.detectarCoincidencias();

        proceso.generarPropuesta();

        return proceso;
    }

}