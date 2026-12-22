package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.Data;

import java.util.List;

@Data
public class RankingAlgoritmoDTO {
    private String nombreAlgoritmo;
    private List<NecesidadPuntuadaDTO> necesidades;
}
