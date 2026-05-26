package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;

import java.util.List;

public interface Algoritmo {

    List<ResultadoIndividual> evaluarDonacion(Donacion donacion, List<Necesidad> necesidades);

}
