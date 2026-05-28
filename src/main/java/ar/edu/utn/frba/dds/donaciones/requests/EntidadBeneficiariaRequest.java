package ar.edu.utn.frba.dds.donaciones.requests;

import jakarta.validation.constraints.NotBlank;

public record EntidadBeneficiariaRequest(
            @NotBlank(message = "La razón social es obligatoria") String razonSocial,
            String descripcionGeneral
    ) {}


