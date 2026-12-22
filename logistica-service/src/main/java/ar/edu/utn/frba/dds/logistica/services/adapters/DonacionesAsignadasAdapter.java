package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.logistica.pubs.PublicadorCambioEstadoDonacion;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DonacionesAsignadasAdapter implements IntegracionDonaciones {

  private final PublicadorCambioEstadoDonacion publicadorCambioEstado;

  public DonacionesAsignadasAdapter(PublicadorCambioEstadoDonacion publicadorCambioEstado) {
    this.publicadorCambioEstado = publicadorCambioEstado;
  }

  @Override
  public void marcarListaParaEntregar(UUID idDonacion) {
    publicadorCambioEstado.publicar(new CambioEstadoDonacionEventoDTO(
        idDonacion,
        "LISTA_PARA_ENTREGAR",
        "Ruta asignada por el planificador de rutas"));
  }
}
