package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;

public interface PublicadorCambioEstadoDonacion {

  void publicar(CambioEstadoDonacionEventoDTO evento);
}
