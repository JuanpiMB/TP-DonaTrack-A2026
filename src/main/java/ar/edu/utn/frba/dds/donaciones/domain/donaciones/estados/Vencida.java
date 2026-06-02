package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.Data;

import java.util.Date;

@Data
public class Vencida extends EstadoDonacion {
    private final String nombre;

    public void marcarComoVencida(DonacionResultante donacion, String motivo){
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new Vencida("Vencida"),
                new Date(),
                "La entrega no se realizo en el plazo adecuado"
        );
        donacion.setEstado(new Vencida("Vencida"));
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}
