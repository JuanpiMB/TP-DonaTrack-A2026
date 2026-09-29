package ar.edu.utn.frba.dds.webclient.exceptions;

public class ServicioException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public ServicioException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
