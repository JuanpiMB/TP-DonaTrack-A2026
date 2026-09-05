package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import java.util.List;

public class RankingAlgoritmo {

    private String nombreAlgoritmo; // <-- Cambiamos el objeto por un String
    private List<NecesidadPuntuada> necesidades;

    public RankingAlgoritmo() {}

    public RankingAlgoritmo(Algoritmo algoritmo, List<NecesidadPuntuada> necesidades) {
        this.nombreAlgoritmo = algoritmo.getNombre();
        this.necesidades = necesidades;
    }

    public String getNombreAlgoritmo() {
        return nombreAlgoritmo;
    }

    public void setNombreAlgoritmo(String nombreAlgoritmo) {
        this.nombreAlgoritmo = nombreAlgoritmo;
    }

    public List<NecesidadPuntuada>getNecesidades() {
        return necesidades;
    }

    public void setNecesidades(List<NecesidadPuntuada> necesidades) {
        this.necesidades = necesidades;
    }
}