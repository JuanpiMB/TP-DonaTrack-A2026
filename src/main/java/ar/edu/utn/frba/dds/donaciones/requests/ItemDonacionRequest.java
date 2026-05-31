package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = false)
public record ItemDonacionRequest (
    @NotNull (message = "La donacion debe tener un bien a donar")Bien bienADonar,
    @NotNull (message = "Debe haber una cantidad asociada")Integer cantidad,
    @NotNull (message = "Se debe especificar el uso") Boolean esUsado,
    @NotNull (message = "Debe tener una fecha de vencimiento asociada") LocalDate fechaDeVencimiento
){
    public Bien getBienADonar(){
        return bienADonar;
    }
    public Integer getCantidad(){
        return cantidad;
    }
    public Boolean getEsUsado(){
        return esUsado;
    }
    public LocalDate getFechaDeVencimiento(){
        return fechaDeVencimiento;
    }

}
