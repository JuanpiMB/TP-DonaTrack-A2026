package ar.edu.utn.frba.dds.donaciones.requests;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        String nombre
) {
}