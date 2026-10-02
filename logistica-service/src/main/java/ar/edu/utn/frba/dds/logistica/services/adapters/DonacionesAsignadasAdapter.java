package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.logistica.domain.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.pubs.PublicadorCambioEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionAsignadaRepository;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DonacionesAsignadasAdapter implements IntegracionDonaciones {

  private final DonacionAsignadaRepository donacionAsignadaRepository;
  private final PublicadorCambioEstadoDonacion publicadorCambioEstado;

  public DonacionesAsignadasAdapter(
          DonacionAsignadaRepository donacionAsignadaRepository,
          PublicadorCambioEstadoDonacion publicadorCambioEstado
  ) {
    this.donacionAsignadaRepository = donacionAsignadaRepository;
    this.publicadorCambioEstado = publicadorCambioEstado;
  }

  // Solo las PENDIENTE: las ya enviadas a planificar o ruteadas no vuelven a entrar al job
  @Override
  public List<EntregaPlanificable> obtenerAsignadas() {
    return donacionAsignadaRepository.buscarPendientes().stream()
        .map(this::aEntregaPlanificable)
        .toList();
  }

  private EntregaPlanificable aEntregaPlanificable(DonacionAsignadaLogistica donacion) {
    return new EntregaPlanificable(
        donacion.getIdDonacionResultante(),
        donacion.getDireccionEntidad(),
        donacion.getDescripcionBien(),
        donacion.getCantidad(),
        donacion.getEntidadId(),
        donacion.getLatitudEntidad(),
        donacion.getLongitudEntidad(),
        donacion.getPesoTotalKg(),
        donacion.getVolumenTotalM3());
  }

  @Override
  public void marcarListaParaEntregar(UUID idDonacion) {
    publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
        idDonacion,
        "LISTA_PARA_ENTREGAR",
        "Ruta asignada por el planificador de rutas"));
  }
}
