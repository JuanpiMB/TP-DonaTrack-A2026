package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.logistica.domain.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.messaging.PublicadorCambioEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionesAsignadasStore;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Implementación de la integración con Donaciones vía read-model por eventos.
 * Lee las donaciones asignadas del store local (alimentado por RabbitMQ) y pide
 * los cambios de estado publicando eventos hacia Donaciones.
 */
@Component
public class DonacionesAsignadasAdapter implements IntegracionDonaciones {

  private final DonacionesAsignadasStore store;
  private final PublicadorCambioEstadoDonacion publicadorCambioEstado;

  public DonacionesAsignadasAdapter(
          DonacionesAsignadasStore store,
          PublicadorCambioEstadoDonacion publicadorCambioEstado
  ) {
    this.store = store;
    this.publicadorCambioEstado = publicadorCambioEstado;
  }

  @Override
  public List<EntregaPlanificable> obtenerAsignadas() {
    return store.obtenerTodas().stream()
        .map(this::aEntregaPlanificable)
        .toList();
  }

  private EntregaPlanificable aEntregaPlanificable(DonacionAsignadaLogistica donacion) {
    return new EntregaPlanificable(
        donacion.idDonacionResultante(),
        donacion.direccionEntidad(),
        donacion.descripcionBien(),
        donacion.cantidad(),
        donacion.entidadId(),
        donacion.latitudEntidad(),
        donacion.longitudEntidad(),
        donacion.pesoTotalKg(),
        donacion.volumenTotalM3());
  }

  @Override
  public void marcarListaParaEntregar(Long idDonacion) {
    publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
        idDonacion,
        "LISTA_PARA_ENTREGAR",
        "Ruta asignada por el planificador de rutas"));
  }
}
