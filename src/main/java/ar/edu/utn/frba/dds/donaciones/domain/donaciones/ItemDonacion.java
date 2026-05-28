package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;

import lombok.*;

@Data
@AllArgsConstructor
public class ItemDonacion {
    private Bien bienADonar;
    private Integer cantidad;
    private Boolean esUsado;
    private LocalDate fechaDeVencimiento;
    private Donacion donacionOrigen;

    //----------------------------- METODOS ------------------------------

    public boolean estaVencido(){
        return fechaDeVencimiento.isBefore(LocalDate.now());
    }
}
