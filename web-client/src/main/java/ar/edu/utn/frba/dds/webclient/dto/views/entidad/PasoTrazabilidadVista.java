package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

// modificador: "cumplido", "actual" o "bloqueado" (sufijo de la clase linea_tiempo_item_*)
public record PasoTrazabilidadVista(
        String titulo,
        String texto,
        String fecha,
        String fechaIso,
        String motivo,
        String modificador
) {
}
