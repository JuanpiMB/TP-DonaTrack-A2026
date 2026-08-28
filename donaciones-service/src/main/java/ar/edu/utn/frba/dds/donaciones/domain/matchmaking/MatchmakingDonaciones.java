package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.Data;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;

@Data
public class MatchmakingDonaciones {
    @NonNull private List<Algoritmo> algoritmosAUtilizar;
    @NonNull private List<Necesidad> necesidades;
    @NonNull private List<EntidadBeneficiaria> entidades;

    public PropuestaAsignacion procesarDonacion(DonacionResultante donacion) {

        List<RankingAlgoritmo> rankings = new ArrayList<>();

        // 1. Filtramos comparando directamente con la subcategoría asignada a la DonacionResultante
        List<Necesidad> necesidadesCompatibles =
                necesidades.stream()
                        .filter(n -> n.getSubcategoria() != null
                                && donacion.getSubcategoria() != null
                                && n.getSubcategoria().equals(donacion.getSubcategoria()))
                        .toList();

        // 2. Evaluamos usando los algoritmos (los cuales ya actualizamos para soportar el nuevo diseño)
        for (Algoritmo algoritmo : algoritmosAUtilizar) {
            List<NecesidadPuntuada> resultados = algoritmo.evaluarDonacion(donacion, necesidadesCompatibles, entidades);
            rankings.add(new RankingAlgoritmo(algoritmo, resultados));
        }

        // 3. Generamos la propuesta
        PropuestaAsignacion propuesta = new PropuestaAsignacion(donacion, rankings, EstadoPropuesta.PENDIENTE);

        return propuesta;
    }
}