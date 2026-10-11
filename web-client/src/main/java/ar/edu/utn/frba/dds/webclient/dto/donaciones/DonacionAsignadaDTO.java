
package ar.edu.utn.frba.dds.webclient.dto.donaciones;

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
        String estado
) {
}
