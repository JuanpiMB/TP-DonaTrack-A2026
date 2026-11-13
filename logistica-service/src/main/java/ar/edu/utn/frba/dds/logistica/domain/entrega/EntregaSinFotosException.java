package ar.edu.utn.frba.dds.logistica.domain.entrega;

public class EntregaSinFotosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntregaSinFotosException() {
        super("Para confirmar la recepción hay que adjuntar al menos una foto de lo recibido");
    }
}
