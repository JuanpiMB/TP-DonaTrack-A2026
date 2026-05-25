package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.Data;

import java.util.Date;

@Data
public class Vencida {
    private final String nombre;

    public HistorialEstados marcarComoVencida(Donacion donacion){
        return new HistorialEstados(
                donacion.getEstado(),
                new Vencida("Vencida"),
                new Date()
        );
    }
}
