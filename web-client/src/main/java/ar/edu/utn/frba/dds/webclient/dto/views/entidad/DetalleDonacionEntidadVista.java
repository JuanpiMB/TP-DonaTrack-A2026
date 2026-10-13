package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import java.util.List;

public record DetalleDonacionEntidadVista(
        String titulo,
        String estadoTexto,
        String estadoClase,
        String descripcion,
        String categoria,
        String subcategoria,
        Integer cantidad,
        String peso,
        String volumen,
        String direccion,
        String asignadaEl,
        String asignadaElIso,
        boolean enTraslado,
        boolean entregada,
        List<PasoTrazabilidadVista> pasos
) {
}
