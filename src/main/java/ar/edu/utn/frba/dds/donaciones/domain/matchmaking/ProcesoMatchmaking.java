package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Data
@AllArgsConstructor
public class ProcesoMatchmaking {

    private Donacion donacion;
    private List<EntidadBeneficiaria> coincidencias;
    private List<RankingAlgoritmo> rankings;
    private PropuestaAsginacion propuestaFinal;

    public ProcesoMatchmaking(Donacion donacion) {
    }

    public List<EntidadBeneficiaria> detectarCoincidencias(){

        if(rankings.size() < 2){
            return Collections.emptyList();
        }

        Set<EntidadBeneficiaria> primerConjunto =
                rankings.get(0).getEntidades().stream().
                        map(EntidadPuntuada::entidad).
                        collect(Collectors.toSet());


        List<EntidadBeneficiaria> interseccion =
                rankings.get(1).getEntidades().stream()
                .map(EntidadPuntuada::entidad)
                .filter(primerConjunto::contains)
                .toList();

        this.coincidencias = interseccion;

        return interseccion;
    }

    public void generarPropuesta(){

        this.propuestaFinal = new PropuestaAsginacion(
                this.donacion,
                this.coincidencias,
                EstadoPropuesta.PENDIENTE
        );

    }

}
