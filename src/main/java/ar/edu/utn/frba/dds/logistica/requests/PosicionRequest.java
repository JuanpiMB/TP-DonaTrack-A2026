package ar.edu.utn.frba.dds.logistica.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = false)
public record PosicionRequest (
    Long idDispositivoGPS,

    @NotNull (message = "La latitud no debe ser nula")
    @DecimalMin(value = "-90.0", message = "La latitud debe ser mayor o igual a -90")
    @DecimalMax(value = "90.0", message = "La latitud debe ser menor o igual a 90")
    Double latitud,

    @NotNull (message = "La longitud no debe ser nula")
    @DecimalMin(value = "-180.0", message = "La longitud debe ser mayor o igual a -180")
    @DecimalMax(value = "180.0", message = "La longitud debe ser menor o igual a 180")
    Double longitud,

    @NotNull (message = "La velocidad no debe ser nula")
    @PositiveOrZero(message = "La velocidad no puede ser negativa")
    Double velocidadKmh,

    @NotNull (message = "La fecha no debe ser nula")
    LocalDateTime timestamp
){

}
