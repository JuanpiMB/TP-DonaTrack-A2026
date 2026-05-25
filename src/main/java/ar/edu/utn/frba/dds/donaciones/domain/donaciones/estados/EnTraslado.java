package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class EnTraslado {
    private final String nombre;

    public HistorialEstados confirmarEntrega(Donacion donacion){
        return ((new Entregada("Entregada")).marcarComoEntregada(donacion));
    }

    public HistorialEstados marcarComoFallida(Donacion donacion, String motivo){
        return ((new EntregaFallida("Fallida")).volverADeposito(donacion));
    }
}
