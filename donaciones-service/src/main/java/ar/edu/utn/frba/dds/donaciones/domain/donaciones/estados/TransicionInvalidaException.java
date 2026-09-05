package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;

import java.util.Set;

public class TransicionInvalidaException extends RuntimeException {

    public TransicionInvalidaException(EstadoDonacion desde,
                                       EstadoDonacion hacia,
                                       Set<EstadoDonacion> posibles) {
        super("No se puede pasar de " + desde + " a " + hacia
                + ". Transiciones posibles desde " + desde + ": " + posibles);
    }
}
