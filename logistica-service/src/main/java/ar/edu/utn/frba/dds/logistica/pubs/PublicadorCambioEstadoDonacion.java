package ar.edu.utn.frba.dds.logistica.pubs;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import org.apache.coyote.BadRequestException;

public interface PublicadorCambioEstadoDonacion {

  void publicar(CambioEstadoDonacionEventoDTO evento);
}
