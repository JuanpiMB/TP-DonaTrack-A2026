package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.MatchmakingDonaciones;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MatchmakingService {

    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final NecesidadService necesidadService;
    private final PropuestaService propuestaService;
    private final PropuestaRepository propuestaRepository;
    private final List<Algoritmo> algoritmos;

    public MatchmakingService(
            EntidadBeneficiariaService entidadBeneficiariaService,
            NecesidadService necesidadService,
            PropuestaService propuestaService,
            PropuestaRepository propuestaRepository,
            List<Algoritmo> algoritmos
    ) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.necesidadService = necesidadService;
        this.propuestaService = propuestaService;
        this.propuestaRepository = propuestaRepository;
        this.algoritmos = algoritmos;
    }

    public void ejecutarMatchmaking(Donacion donacion) {
        List<Necesidad> necesidadesTotales = necesidadService.obtenerNecesidadesActivas();
        List<EntidadBeneficiaria> entidades = entidadBeneficiariaService.obtenerEntidades();

        for (DonacionResultante resultante : donacion.getDonacionesResultantes()) {
            if (resultante.getEstado() != EstadoDonacion.EN_DEPOSITO) continue;

            List<Necesidad> necesidadesPendientes = necesidadesTotales.stream()
                    .filter(n -> !existePropuestaPara(resultante.getId_donacion_resultante(), n.getId_necesidad()))
                    .toList();

            if (necesidadesPendientes.isEmpty()) continue;

            MatchmakingDonaciones matchmakingDonaciones = new MatchmakingDonaciones(
                    this.algoritmos,
                    necesidadesPendientes,
                    entidades
            );

            PropuestaAsignacion propuesta = matchmakingDonaciones.procesarDonacion(resultante);

            if (propuesta != null) {
                propuestaRepository.save(propuesta);
            }
        }
    }

    public boolean existePropuestaPara(UUID idDonacionResultante, UUID idNecesidad) {
        List<PropuestaAsignacion> propuestas = propuestaService.obtenerPropuestasPorIdDonacion(idDonacionResultante);

        return propuestas.stream()
                .flatMap(p -> p.getPosiblesRankings().stream())
                .flatMap(ranking -> ranking.getNecesidades().stream())
                .anyMatch(np -> idNecesidad.equals(np.idNecesidad()));
    }

}