package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ListaParaEntregar extends EstadoDonacion {
    private final String nombre;

    public void iniciarTraslado(DonacionResultante donacion){
        // Implementar logica para iniciarTraslado
        donacion.setEstado(new EnTraslado("En traslado"));
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new EnTraslado("En traslado"),
                new Date(),
                "El traslado se asigno correctamente"
        );
        donacion.agregarEstadoAlHistorial(historialNuevo);
    }
}