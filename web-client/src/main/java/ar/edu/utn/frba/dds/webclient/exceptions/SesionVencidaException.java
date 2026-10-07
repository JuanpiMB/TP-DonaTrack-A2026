package ar.edu.utn.frba.dds.webclient.exceptions;

public class SesionVencidaException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public SesionVencidaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
