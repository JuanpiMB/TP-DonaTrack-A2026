package ar.edu.utn.frba.dds.logistica.services.ports;

import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import java.util.List;
import java.util.UUID;

public interface IntegracionDonaciones {

  List<EntregaPlanificable> obtenerAsignadas();

  void marcarListaParaEntregar(UUID idDonacion);
}
