package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.EntidadPuntuada;

import java.util.List;

public interface Algoritmo {
    String getNombre();
    List<EntidadPuntuada> evaluarDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades);
}
