package ar.edu.utn.frba.dds.autenticacion.events;

import java.util.UUID;

public record RecuperacionCuentaGoogle(UUID idUsuario, String nombre, String correo) {
}
