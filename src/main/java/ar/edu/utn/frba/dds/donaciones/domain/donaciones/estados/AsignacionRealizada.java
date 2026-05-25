package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class AsignacionRealizada {
    private final String nombre;

    public HistorialEstados planificarRuta(Donacion donacion){
        // Implementar logica para planificar una ruta

        return new HistorialEstados(
                donacion.getEstado(),
                new AsignacionRealizada("Asignacion Realizada"),
                new Date()
        );
    }
}