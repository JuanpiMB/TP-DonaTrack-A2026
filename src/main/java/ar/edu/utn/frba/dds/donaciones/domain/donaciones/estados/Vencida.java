package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.Data;

import java.util.Date;

@Data
public class Vencida extends EstadoDonacion {
    private final String nombre;

    public void marcarComoVencida(Donacion donacion, String motivo){
        donacion.setEstado(new Vencida("Vencida"));
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new Vencida("Vencida"),
                new Date(),
                "La entrega no se realizo en el plazo adecuado"
        );
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}
