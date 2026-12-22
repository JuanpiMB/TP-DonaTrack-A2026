package ar.edu.utn.frba.dds.logistica.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AsignarCamionRequest(
        @NotNull(message = "El id del camion es obligatorio")
        UUID idCamion) { }
