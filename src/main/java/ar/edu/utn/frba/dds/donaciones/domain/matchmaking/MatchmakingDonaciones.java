package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
public class MatchmakingDonaciones {

    private List<Algoritmo> algoritmosAUtilizar;
    private List<Donacion> donaciones;
    private Donacion donacionElegida;
    private List<EntidadBeneficiaria> todasEntidades;

    public void seleccionarDonacionAleatoria() {
        List<Donacion> donacionesEnDeposito = donaciones.stream()
                .filter(d -> d.getEstado() == EstadoDonacion.EN_DEPOSITO)
                .toList();

        if (!donacionesEnDeposito.isEmpty()) {
            Random random = new Random();

            int indiceAleatorio = random.nextInt(donacionesEnDeposito.size());

            Donacion donacionElegida = donacionesEnDeposito.get(indiceAleatorio);

            correrAlgoritmos(donacionElegida);
        }
    }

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