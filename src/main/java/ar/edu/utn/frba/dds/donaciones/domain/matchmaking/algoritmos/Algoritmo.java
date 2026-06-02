package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;

import java.util.List;

public interface Algoritmo {
    String getNombre();
    List<NecesidadPuntuada> evaluarDonacion(DonacionResultante donacionResultante, List<Necesidad> necesidades, List<EntidadBeneficiaria> entidades);
}
