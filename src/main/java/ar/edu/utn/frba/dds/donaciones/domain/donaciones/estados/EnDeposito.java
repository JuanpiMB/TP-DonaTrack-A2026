package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class EnDeposito implements EstadoDonacion {
    private final String nombre;

    public EstadoDonacion asignar(Donacion donacion, EntidadBeneficiaria entidadBeneficiaria){
        //Implementar logica de asignacion
        return new HistorialEstados(
                donacion.getEstado(),
                new AsignacionRealizada("Asignada"),
                new Date()
        );
    }
}
