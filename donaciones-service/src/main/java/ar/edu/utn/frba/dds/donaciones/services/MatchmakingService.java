package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.RankingAlgoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MatchmakingService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final NecesidadRepository necesidadRepository;
    private final PropuestaService propuestaService;
    private final List<Algoritmo> algoritmos;

    public MatchmakingService(
            EntidadBeneficiariaRepository entidadBeneficiariaRepository,
            NecesidadRepository necesidadRepository,
            PropuestaService propuestaService,
            List<Algoritmo> algoritmos
    ) {
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.necesidadRepository = necesidadRepository;
        this.propuestaService = propuestaService;
        this.algoritmos = algoritmos;
    }

    @Transactional
    public void ejecutarMatchmaking(Donacion donacion) {
        List<PropuestaAsignacion> propuestas = new ArrayList<>();

        List<EntidadBeneficiaria> entidades = entidadBeneficiariaRepository.findAll();
        List<Necesidad> necesidades = necesidadRepository.findAll();

        for (DonacionResultante donacionResultante : donacion.getDonacionesResultantes()) {
            List<RankingAlgoritmo> rankings = new ArrayList<>();

            // Evaluamos la donación resultante con cada algoritmo inyectado
            for (Algoritmo algoritmo : algoritmos) {
                List<NecesidadPuntuada> resultados = algoritmo.evaluarDonacion(donacionResultante, necesidades, entidades);
                rankings.add(new RankingAlgoritmo(algoritmo, resultados));
            }

            PropuestaAsignacion propuesta = new PropuestaAsignacion(donacionResultante, rankings, EstadoPropuesta.PENDIENTE);
            propuestas.add(propuesta);
        }

        propuestaService.añadirPropuestas(propuestas);
    }
}