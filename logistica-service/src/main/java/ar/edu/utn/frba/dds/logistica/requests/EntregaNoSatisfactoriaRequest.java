package ar.edu.utn.frba.dds.logistica.requests;

import jakarta.validation.constraints.NotBlank;

public record EntregaNoSatisfactoriaRequest(
        @NotBlank(message = "El motivo de la entrega no satisfactoria es obligatorio")
        String motivo,

        Boolean replanificable
) {
}