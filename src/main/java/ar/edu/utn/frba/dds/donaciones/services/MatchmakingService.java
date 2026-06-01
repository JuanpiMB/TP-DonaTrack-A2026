package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;

public class MatchmakingService {
    private EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    public MatchmakingService(EntidadBeneficiariaRepository entidadBeneficiariaRepository){
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    }

    public void ejecutarMatchmaking(Donacion donacion){
        for(ItemDonacion item: donacion.getBienesDonados()){

        }

    }
}
