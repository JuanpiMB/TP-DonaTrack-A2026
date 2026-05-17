package ar.edu.utn.frba.dds.donaciones.models.entities.donaciones;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class itemDonacion {

    private Bien bienADonar;
    private Integer cantidad;
    private Boolean esUsado;
    private LocalDate fechaDeVencimiento;

    //----------------------------- METODOS ------------------------------

    public boolean estaVencido(){
        return fechaDeVencimiento.isBefore(LocalDate.now());
    }
}
