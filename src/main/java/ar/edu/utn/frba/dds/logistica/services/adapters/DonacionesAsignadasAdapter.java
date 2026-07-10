package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DonacionesAsignadasAdapter implements IntegracionDonaciones {

  private final DonacionService donacionService;

  public DonacionesAsignadasAdapter(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  @Override
  public List<EntregaPlanificable> obtenerAsignadas() {
    return donacionService.obtenerDonacionesAsignadas().stream()
        .map(this::aEntregaPlanificable)
        .toList();
  }

  private EntregaPlanificable aEntregaPlanificable(DonacionAsignadaDTO donacionAsignada) {
    return new EntregaPlanificable(donacionAsignada.idDonacion(), donacionAsignada.direccionEntidad(),
        donacionAsignada.descripcionBien(), donacionAsignada.cantidad(), donacionAsignada.idEntidadBeneficiaria(),
        donacionAsignada.latitudEntidad(), donacionAsignada.longitudEntidad(),
        donacionAsignada.pesoTotalKg(), donacionAsignada.volumenTotalM3());
  }

  @Override
  public void marcarListaParaEntregar(Long idDonacion) {
    donacionService.marcarListaParaEntregar(idDonacion);
  }
}
