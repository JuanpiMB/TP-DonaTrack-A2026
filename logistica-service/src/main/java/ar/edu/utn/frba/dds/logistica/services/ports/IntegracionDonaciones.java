package ar.edu.utn.frba.dds.logistica.services.ports;

import java.util.UUID;

// Lo que Logística le informa a Donaciones; las donaciones a planificar ya viven en Logística
public interface IntegracionDonaciones {

  void marcarListaParaEntregar(UUID idDonacion);
}
