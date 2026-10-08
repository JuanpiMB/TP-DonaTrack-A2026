package ar.edu.utn.frba.dds.webclient.dto.views.admin.ranking;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EntradaRankingVista {
    private int posicion;
    private String nombre;
    private String misiones;
    private int alturaBarra;
    private boolean podio;
}
