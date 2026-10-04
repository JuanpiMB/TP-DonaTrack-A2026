package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.MatchmakingDonaciones;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos.Algoritmo;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionResultanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchmakingService {

    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final NecesidadService necesidadService;
    private final PropuestaRepository propuestaRepository;
    private final DonacionResultanteRepository donacionResultanteRepository;
    private final List<Algoritmo> algoritmos;

    public MatchmakingService(
            EntidadBeneficiariaService entidadBeneficiariaService,
            NecesidadService necesidadService,
            PropuestaRepository propuestaRepository,
            DonacionResultanteRepository donacionResultanteRepository,
            List<Algoritmo> algoritmos
    ) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.necesidadService = necesidadService;
        this.propuestaRepository = propuestaRepository;
        this.donacionResultanteRepository = donacionResultanteRepository;
        this.algoritmos = algoritmos;
    }

    // Una resultante en depósito tiene como máximo UNA propuesta pendiente, con el ranking
    // completo de necesidades candidatas. Solo se generan propuestas para las resultantes
    // que no tienen ninguna pendiente (nuevas, o cuya propuesta se borró).
    public List<DonacionResultante> resultantesSinPropuesta() {
        return donacionResultanteRepository.buscarSinPropuesta(
                EstadoDonacion.EN_DEPOSITO,
                EstadoPropuesta.PENDIENTE
        );
    }

    public int generarPropuestas(List<DonacionResultante> resultantes) {
        List<Necesidad> necesidades = necesidadService.obtenerNecesidadesActivas();
        List<EntidadBeneficiaria> entidades = entidadBeneficiariaService.obtenerEntidades();

        if (necesidades.isEmpty()) {
            return 0;
        }

        MatchmakingDonaciones matchmakingDonaciones = new MatchmakingDonaciones(
                this.algoritmos,
                necesidades,
                entidades
        );

        int generadas = 0;
        for (DonacionResultante resultante : resultantes) {
            try {
                PropuestaAsignacion propuesta = matchmakingDonaciones.procesarDonacion(resultante);

                if (propuesta != null && propuesta.tieneCandidatos()) {
                    propuestaRepository.save(propuesta);
                    generadas++;
                }
            } catch (RuntimeException e) {
                // Un error en una resultante no debe cortar la generación del resto
                System.out.println("❌ [MATCHMAKING] Error generando propuesta para la resultante "
                        + resultante.getId_donacion_resultante() + ": " + e.getMessage());
            }
        }
        return generadas;
    }
}
