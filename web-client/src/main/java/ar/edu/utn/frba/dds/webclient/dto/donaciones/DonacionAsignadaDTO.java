
package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public record DonacionAsignadaDTO(
        UUID idDonacion,
        String descripcionBien,
        Integer cantidad,
        Double pesoTotalKg,
        Double volumenTotalM3,
        UUID idEntidadBeneficiaria,
        String direccionEntidad,
        Double latitudEntidad,
        Double longitudEntidad,
        String estado,
        String subcategoria,
        String categoria,
        List<HistorialEstadoDTO> historialEstados
) {

  public boolean tieneEstado(String otroEstado) {
    return estado != null && estado.equals(otroEstado);
  }

  // null si el backend manda un estado que la vista no conoce
  public EstadoDonacionVista estadoVista() {
    return Arrays.stream(EstadoDonacionVista.values())
            .filter(e -> e.name().equals(estado))
            .findFirst()
            .orElse(null);
  }
}
