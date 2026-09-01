package ar.edu.utn.frba.dds.logistica.domain;

import java.util.UUID;

public record EntregaPlanificable(UUID idDonacion, String direccionDestino, String descripcion, Integer cantidad, UUID idEntidadBeneficiaria, Double latitud, Double longitud, Double pesoKg, Double volumenM3) {
}
