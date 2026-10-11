package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

// Un filtro rápido por estado. estado == null es "Todas".
public record FiltroEstadoVista(
        String estado,
        String texto,
        long cantidad,
        boolean activo
) {
}