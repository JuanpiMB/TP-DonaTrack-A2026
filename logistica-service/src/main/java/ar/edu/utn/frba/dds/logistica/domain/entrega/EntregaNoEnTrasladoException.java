package ar.edu.utn.frba.dds.logistica.domain.entrega;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;

public class EntregaNoEnTrasladoException extends RuntimeException {

    public EntregaNoEnTrasladoException(EstadoEntrega estadoActual) {
        super("La entrega no está en traslado: su estado es " + estadoActual);
    }
}
