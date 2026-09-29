package ar.edu.utn.frba.dds.donaciones.events;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;

public record DonanteImportadoEvent(Donante donante, String passwordTemporal) {
}
