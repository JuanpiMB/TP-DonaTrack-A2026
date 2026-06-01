package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.Date;

@Data
public class EntregaFallida extends EstadoDonacion {
    @NonNull final String nombre;

    public void volverADeposito(DonacionResultante donacion){
        // Implementar logica para volver a deposito
        var historialNuevo = new HistorialEstados(
                donacion.getEstado(),
                new EnDeposito("En Deposito"),
                new Date(),
                "La entrega fallo, vuelve al deposito"
        );
        donacion.setEstado(new EnDeposito("En deposito"));
        donacion.agregarEstadoAlHistorial(historialNuevo);

    }
}
