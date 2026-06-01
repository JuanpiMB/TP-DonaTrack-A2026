package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.MatchmakingDonaciones;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;

import java.util.ArrayList;
import java.util.List;

public class MatchmakingService{
    private EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private NecesidadRepository necesidadRepository;
    public MatchmakingService(EntidadBeneficiariaRepository entidadBeneficiariaRepository, NecesidadRepository necesidadRepository){
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.necesidadRepository = necesidadRepository;
    }

    public List<PropuestaAsignacion> ejecutarMatchmaking(List<Algoritmo> algoritmos, Donacion donacion){
        List<PropuestaAsignacion> propuestas = new ArrayList<>();
        List<EntidadBeneficiaria> entidades = entidadBeneficiariaRepository.getEntidades();
        List<Necesidad> necesidades = necesidadRepository.getNecesidades();
        MatchmakingDonaciones matchmaking = new MatchmakingDonaciones(algoritmos, necesidades, entidades);

        for(DonacionResultante donacionResultante: donacion.getBienesDonados()){
            PropuestaAsignacion propuesta = matchmaking.procesarDonacion(donacionResultante);
            propuestas.add(propuesta);
        }
        return propuestas;
    }
}
