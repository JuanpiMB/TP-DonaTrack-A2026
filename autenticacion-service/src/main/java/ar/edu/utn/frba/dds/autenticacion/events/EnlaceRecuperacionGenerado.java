package ar.edu.utn.frba.dds.autenticacion.events;

import java.util.UUID;

public record EnlaceRecuperacionGenerado(UUID idUsuario, String nombre, String correo,
                                         String enlace, long minutosVigencia) {
}
