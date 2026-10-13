package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import java.util.UUID;

// form: los mismos datos, listos para precargar el modal de edición
public record RepresentanteVista(
        UUID id,
        String nombre,
        String documento,
        String direccion,
        String correo,
        String telefono,
        String whatsapp,
        String medio,
        RepresentanteForm form
) {
}
