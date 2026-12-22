package ar.edu.utn.frba.dds.logistica.services.ports;

// El planificador no recibió el lote: no va a llegar callback para ese pedido
public class PlanificacionNoEnviadaException extends RuntimeException {

  public PlanificacionNoEnviadaException(String mensaje) {
    super(mensaje);
  }

  public PlanificacionNoEnviadaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
