package ar.edu.utn.frba.dds.donaciones.dto;

public record DonacionAsignadaDTO(
    Long idDonacion,
    String descripcionBien,
    Integer cantidad,
    Double pesoTotalKg,
    Double volumenTotalM3,
    Long idEntidadBeneficiaria,
    String direccionEntidad,
    Double latitudEntidad,
    Double longitudEntidad
) {
}
