package ar.edu.utn.frba.dds.logistica.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = false)
public record DispositivoGPSRequest (
        @NotNull (message = "La id del dispositivo no puede ser nula")
        Long idDispositivoGPS,

        Long idCamion
){

}