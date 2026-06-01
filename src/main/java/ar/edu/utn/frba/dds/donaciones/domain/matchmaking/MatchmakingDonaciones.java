package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.Data;
import lombok.NonNull;
import java.util.List;

@Data
public class MatchmakingDonaciones{
    @NonNull private List<Algoritmo> algoritmosAUtilizar;
    @NonNull private List<Necesidad> necesidades;
    @NonNull private List<EntidadBeneficiaria> entidades;

    public PropuestaAsignacion procesarDonacion(ItemDonacion itemDonacion) {
        for (Algoritmo algoritmo : algoritmosAUtilizar) {
            List<NecesidadPuntuada> resultados = algoritmo.evaluarDonacion(itemDonacion, necesidades, entidades);
            List<EntidadPuntuada> entidadesPuntuadas = proceso.transformarAEntidades(resultados);
            proceso.getRankingsGenerados().add(new RankingAlgoritmo(algoritmo, entidadesPuntuadas));
        }

        List<EntidadPuntuada> entidadesSugeridas = proceso.detectarCoincidencias();

        PropuestaAsignacion propuesta = new PropuestaAsignacion();
        propuesta.setDonacion(donacion);
        propuesta.setPosiblesEntidades(entidadesSugeridas);
        propuesta.setEstado(EstadoPropuesta.PENDIENTE);

        return propuesta;
    }
}