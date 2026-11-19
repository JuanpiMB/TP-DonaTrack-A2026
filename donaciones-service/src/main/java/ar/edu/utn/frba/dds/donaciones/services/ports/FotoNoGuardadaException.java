package ar.edu.utn.frba.dds.donaciones.services.ports;

public class FotoNoGuardadaException extends RuntimeException {

  public FotoNoGuardadaException(Throwable causa) {
    super("No se pudo guardar la foto", causa);
  }
}
