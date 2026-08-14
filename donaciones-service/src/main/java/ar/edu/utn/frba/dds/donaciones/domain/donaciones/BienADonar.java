package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class BienADonar {
    Bien bien;
    private Integer cantidad;
    private Boolean esUsado;
    private LocalDate fechaDeVencimiento;

    public boolean estaVencido(){
        return fechaDeVencimiento.isBefore(LocalDate.now());
    }
}
