package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class EntregaFallida {
    private final String nombre;

    public HistorialEstados volverADeposito(Donacion donacion){
        // Implementar logica para volver a deposito

        return new HistorialEstados(
                donacion.getEstado(),
                new EntregaFallida("Fallida"),
                new Date()
        );
    }
}
