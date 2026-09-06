package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

public class TransicionInvalidaException extends RuntimeException {

    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
