package ar.edu.utn.frba.dds.logistica.pubs;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;

public interface PublicadorCambioEstadoDonacion {

  void publicar(CambioEstadoDonacionEventoDTO evento);
}
