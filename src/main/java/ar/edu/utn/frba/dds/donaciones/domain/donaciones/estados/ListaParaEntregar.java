package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ListaParaEntregar {
    private final String nombre;

    public HistorialEstados iniciarTraslado(Donacion donacion){
        // Implementar logica para volver a deposito

        return new HistorialEstados(
                donacion.getEstado(),
                new EnTraslado("En traslado"),
                new Date()
        );
    }
}