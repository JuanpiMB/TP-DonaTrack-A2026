package ar.edu.utn.frba.dds.incentivos.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = false)
public record ConfigurarVisibilidadRequest(
    @NotNull(message = "El campo esVisible es obligatorio")
    Boolean esVisible
) {
}
