package ar.edu.utn.frba.dds.logistica.services.ports.fotos;

public class FotoNoGuardadaException extends RuntimeException {

  public FotoNoGuardadaException(Throwable causa) {
    super("No se pudo guardar la foto", causa);
  }
}
