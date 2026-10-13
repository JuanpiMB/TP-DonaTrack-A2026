package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import java.util.UUID;

public record EntregaConfirmableVista(
        UUID idEntrega,
        String patente,
        String bienes,
        String direccion
) {}
