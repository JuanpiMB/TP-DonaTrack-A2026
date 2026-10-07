package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.Data;

import java.util.UUID;

@Data
public class NecesidadPuntuadaDTO {
    private UUID idNecesidad;
    private UUID idEntidad;
    private double score;
}
