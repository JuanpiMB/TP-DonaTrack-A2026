package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class EnDeposito extends EstadoDonacion {
    private final String nombre;

    public void asignar(DonacionResultante donacion){
        //Implementar logica de asignacion de una donacion a una entidad
        donacion.setEstado(new AsignacionRealizada("Asignada"));
        var historialNuevo =  new HistorialEstados(
                donacion.getEstado(),
                new AsignacionRealizada("Asignada"),
                new Date(),
                "Asignacion realizada correctamente"
        );
        donacion.setEstado(new AsignacionRealizada("Asignada"));
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}
