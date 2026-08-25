package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import lombok.Data;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class PropuestaAsignacion {
    private Long idPropuesta;

    @NonNull
    private DonacionResultante donacion;

    @NonNull
    private List<RankingAlgoritmo> posiblesRankings;

    @NonNull
    private EstadoPropuesta estado;

    private EntidadBeneficiaria entidadFinal;

    public void propuestaResuelta(EntidadBeneficiaria entidadFinal) {
        this.estado = EstadoPropuesta.CONFIRMADA;
        this.entidadFinal = entidadFinal;

        EstadoDonacion estadoAnterior = this.donacion.getEstado();
        EstadoDonacion estadoNuevo = EstadoDonacion.ASIGNACION_REALIZADA;

        this.donacion.setEstado(estadoNuevo);

        if (this.donacion.getHistorialEstados() == null) {
            this.donacion.setHistorialEstados(new ArrayList<>());
        }

        this.donacion.agregarEstadoAlHistorial(
                new HistorialEstados(
                        estadoAnterior,
                        estadoNuevo,
                        new Date(),
                        null,
                        "Asignación confirmada por propuesta"
                )
        );
    }
}