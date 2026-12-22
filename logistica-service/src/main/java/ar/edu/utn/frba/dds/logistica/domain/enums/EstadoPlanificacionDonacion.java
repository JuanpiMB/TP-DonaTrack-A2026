package ar.edu.utn.frba.dds.logistica.domain.enums;

/**
 * Estado logístico de una donación asignada: si ya fue ruteada o todavía hay que planificarla.
 * No reemplaza al estado de la donación, que lo administra el servicio de Donaciones.
 */
public enum EstadoPlanificacionDonacion {
    PENDIENTE,
    EN_PLANIFICACION,
    RUTEADA
}
