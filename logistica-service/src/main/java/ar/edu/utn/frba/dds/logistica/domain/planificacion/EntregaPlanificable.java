package ar.edu.utn.frba.dds.logistica.domain.planificacion;

import ar.edu.utn.frba.dds.logistica.domain.donacion.DonacionAsignadaLogistica;
import java.util.UUID;

public record EntregaPlanificable(UUID idDonacion, String direccionDestino, String descripcion, Integer cantidad, UUID idEntidadBeneficiaria, Double latitud, Double longitud, Double pesoKg, Double volumenM3) {

  public static EntregaPlanificable desde(DonacionAsignadaLogistica donacion) {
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
}
