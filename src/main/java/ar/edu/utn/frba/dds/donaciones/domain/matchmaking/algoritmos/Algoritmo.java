package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.EntidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;

import java.util.List;

public interface Algoritmo {
    String getNombre();
    List<NecesidadPuntuada> evaluarItemDonacion(ItemDonacion itemDonacion, List<Necesidad> necesidades, EntidadBeneficiaria entidades);
}
