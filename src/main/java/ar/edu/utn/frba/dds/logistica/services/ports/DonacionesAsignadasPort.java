package ar.edu.utn.frba.dds.logistica.services.ports;

import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import java.util.List;

public interface DonacionesAsignadasPort {

  List<EntregaPlanificable> obtenerAsignadas();
}
