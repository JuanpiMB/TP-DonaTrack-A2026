package ar.edu.utn.frba.dds.donaciones.dto;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.RankingAlgoritmo;
import java.util.List;
import java.util.UUID;

public record PropuestaAsignacionDTO(
    UUID idPropuesta,
    UUID idDonacionResultante,
    EstadoPropuesta estado,
    List<RankingAlgoritmo> posiblesRankings,
    UUID idEntidadFinal,
    String razonSocialEntidadFinal
) {
}
