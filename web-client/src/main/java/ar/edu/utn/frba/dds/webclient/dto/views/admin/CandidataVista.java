package ar.edu.utn.frba.dds.webclient.dto.views.admin;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class CandidataVista {
    private UUID idEntidad;
    private String nombre;
    private double score;
}
