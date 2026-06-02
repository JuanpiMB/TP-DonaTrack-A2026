package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class Entregada extends EstadoDonacion {
    private String nombre;

    public void marcarComoEntregada(DonacionResultante donacion){
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new Entregada("Entregada"),
                new Date(),
                "La entrega se realizo correctamente"
        );
        donacion.setEstado(new Entregada("Entregada"));
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}
