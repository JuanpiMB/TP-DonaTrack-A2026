package ar.edu.utn.frba.dds.webclient.dto.views.admin.rutas;

import java.util.List;
import java.util.UUID;

public record RutaVista(
        UUID id,
        String fecha,
        String fechaIso,
        String estadoTexto,
        String estadoClase,
        String camion,
        boolean tieneCamion,
        boolean planificada,
        List<String> destinos,
        boolean iniciable
) {
}
