package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import lombok.Data;
import lombok.NonNull;
import java.util.List;

@Data
public class MatchmakingDonaciones{
    @NonNull private List<Algoritmo> algoritmosAUtilizar;
    @NonNull private List<EntidadBeneficiaria> todasEntidades;

    public PropuestaAsignacion procesarDonacion(Donacion donacion) {
        ProcesoMatchmaking proceso = new ProcesoMatchmaking(donacion);

        for (Algoritmo algoritmo : algoritmosAUtilizar) {
            List<EntidadPuntuada> resultados = algoritmo.evaluarDonacion(donacion, todasEntidades);
            proceso.getRankingsGenerados().add(new RankingAlgoritmo(algoritmo, resultados));
        }

        List<EntidadPuntuada> entidadesSugeridas = proceso.detectarCoincidencias();

        PropuestaAsignacion propuesta = new PropuestaAsignacion();
        propuesta.setDonacion(donacion);
        propuesta.setPosiblesEntidades(entidadesSugeridas);
        propuesta.setEstado(EstadoPropuesta.PENDIENTE);

        return propuesta;
    }


    public ProcesoMatchmaking correrAlgoritmos(Donacion donacion) {
        ProcesoMatchmaking proceso = new ProcesoMatchmaking(donacion);

        for (Algoritmo algoritmo : algoritmosAUtilizar) {
            List<EntidadPuntuada> resultados = algoritmo.evaluarDonacion(donacion, todasEntidades);
            proceso.getRankingsGenerados().add(new RankingAlgoritmo(algoritmo, resultados));
        }
        List<EntidadPuntuada> coincidencias = proceso.detectarCoincidencias();
        proceso.generarPropuesta();
        return proceso;
    }
}