package ar.edu.utn.frba.dds.logistica.domain;

public record EntregaPlanificable(Long idDonacion, String direccionDestino, String descripcion, Integer cantidad, Long idEntidadBeneficiaria, Double latitud, Double longitud, Double pesoKg, Double volumenM3) {
}
