package ar.edu.utn.frba.dds.donaciones.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = false)
public record CambioEstadoRequest(@NotBlank(message = "El nuevo estado es obligatorio") String nuevoEstado, String motivo) {
}
