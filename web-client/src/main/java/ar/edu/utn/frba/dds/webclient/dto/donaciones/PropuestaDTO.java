package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class PropuestaDTO {
    private UUID idPropuesta;
    private UUID idDonacionResultante;
    private String estado;
    private List<RankingAlgoritmoDTO> posiblesRankings;
    private UUID idEntidadFinal;
    private String razonSocialEntidadFinal;
}
