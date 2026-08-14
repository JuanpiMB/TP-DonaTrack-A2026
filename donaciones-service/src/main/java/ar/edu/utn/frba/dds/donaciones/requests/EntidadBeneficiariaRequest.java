package ar.edu.utn.frba.dds.donaciones.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;

public record EntidadBeneficiariaRequest(
        @NonNull Long idEntidadBeneficiaria,
        @NotBlank(message = "La razón social es obligatoria") String razonSocial,
        @NotBlank(message = "La dirección es obligatoria") String direccion
) {}


