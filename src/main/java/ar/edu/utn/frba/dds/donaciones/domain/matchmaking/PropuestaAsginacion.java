package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PropuestaAsginacion {

    private Donacion donacion;
    private List<EntidadBeneficiaria> posiblesEntidades;
    private EstadoPropuesta estado;

    public void propuestaResuelta(EntidadBeneficiaria entidadFinal){
        this.estado = EstadoPropuesta.CONFIRMADA;

        this.donacion.getEstado().asignar(this.donacion,
                entidadFinal);
    }
}
