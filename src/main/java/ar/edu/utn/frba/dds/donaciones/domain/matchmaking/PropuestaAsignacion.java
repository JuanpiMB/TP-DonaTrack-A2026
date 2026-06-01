package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import lombok.Data;

import java.util.List;

@Data
public class PropuestaAsignacion {
    private DonacionResultante donacion;
    private List<RankingAlgoritmo> posiblesRankings;
    private EstadoPropuesta estado;

    public void propuestaResuelta(EntidadBeneficiaria entidadFinal){
        this.estado = EstadoPropuesta.CONFIRMADA;

        this.donacion.getEstado().asignar(this.donacion,
                entidadFinal);
    }
}
