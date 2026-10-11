package ar.edu.utn.frba.dds.donaciones.dto;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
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
    EstadoDonacion estado,
    String subcategoria,
    String categoria
) {
}
