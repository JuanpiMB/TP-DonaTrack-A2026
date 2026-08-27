package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;


public record SubcategoriaRequest(
        @NotBlank(message = "El nombre de la subcategoría es obligatorio")
        String nombre,

        @NotNull(message = "El id del donante es obligatorio")
        UUID categoriaId
)
{
}