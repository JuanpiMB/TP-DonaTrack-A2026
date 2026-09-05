package ar.edu.utn.frba.dds.logistica.repositories;

import ar.edu.utn.frba.dds.logistica.domain.DonacionAsignadaLogistica;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

@Repository
public class DonacionesAsignadasStore {

  private final ConcurrentMap<UUID, DonacionAsignadaLogistica> donaciones = new ConcurrentHashMap<>();

  public DonacionAsignadaLogistica guardar(DonacionAsignadaLogistica donacion) {
    donaciones.put(donacion.idDonacionResultante(), donacion);
    return donacion;
  }

  public List<DonacionAsignadaLogistica> obtenerTodas() {
    return List.copyOf(donaciones.values());
  }

  public Optional<DonacionAsignadaLogistica> buscarPorId(UUID idDonacionResultante) {
    return Optional.ofNullable(donaciones.get(idDonacionResultante));
  }

  public void eliminar(UUID idDonacionResultante) {
    donaciones.remove(idDonacionResultante);
  }
}
