package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

// icono: "caja", "camion", "check" o "alerta". enlace y canal pueden ser null.
public record NotificacionVista(
        String titulo,
        String mensaje,
        String fecha,
        String fechaIso,
        String canal,
        String icono,
        String enlace,
        String textoEnlace
) {
}
