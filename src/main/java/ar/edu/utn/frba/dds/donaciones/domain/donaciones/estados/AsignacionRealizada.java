package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class AsignacionRealizada extends EstadoDonacion {
    private final String nombre;

    public void planificarRuta(DonacionResultante donacion){
        //Implementar logica de planificar una ruta
        donacion.setEstado(new ListaParaEntregar("Lista para Entregar"));
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new ListaParaEntregar("Lista para Entregar"),
                new Date(),
                "Ruta planificada correctamente"
        );
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}