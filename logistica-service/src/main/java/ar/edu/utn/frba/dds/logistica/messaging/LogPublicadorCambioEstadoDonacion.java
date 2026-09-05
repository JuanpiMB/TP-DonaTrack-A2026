package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import org.springframework.stereotype.Component;

@Component
public class LogPublicadorCambioEstadoDonacion implements PublicadorCambioEstadoDonacion {

  @Override
  public void publicar(CambioEstadoDonacionEventoDTO evento) {
    if (evento == null) {
      throw new IllegalArgumentException("El evento de cambio de estado no puede ser null");
    }

    System.out.println("[SIN RABBIT] Cambio de estado pendiente de publicar."
        + " idDonacionResultante=" + evento.getIdDonacionResultante()
        + ", nuevoEstado=" + evento.getNuevoEstado()
        + ", motivo=" + evento.getMotivo());
  }
}
