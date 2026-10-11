package ar.edu.utn.frba.dds.webclient.dto.views.admin.ranking;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PeriodoRankingVista {
    private int anio;
    private int mes;
    private String texto;
    private boolean activo;
}
