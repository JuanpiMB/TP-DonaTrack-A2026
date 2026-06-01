package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class EnTraslado extends EstadoDonacion{
    private final String nombre;

    @Override
    public void entregar(DonacionResultante donacion){
        // logica de entregar donacion
        donacion.setEstado(new Entregada("Entregada"));
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new Entregada("Entregada"),
                new Date(),
                "Entregada Correctamente"
        );
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }

    public void marcarComoFallida(DonacionResultante donacion, String motivo){
        // logica de marcar como fallida
        donacion.setEstado(new EntregaFallida("Entregada"));
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new EntregaFallida("Entregada"),
                new Date(),
                "Entrega fallida"
        );
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}
