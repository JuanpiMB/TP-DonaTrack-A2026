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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MatchmakingService {

    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final NecesidadService necesidadService;
    private final PropuestaRepository propuestaRepository;
    private final DonacionResultanteRepository donacionResultanteRepository;
    private final List<Algoritmo> algoritmos;
    private final int mesesVentanaSubAtendidos;

    public MatchmakingService(
            EntidadBeneficiariaService entidadBeneficiariaService,
            NecesidadService necesidadService,
            PropuestaRepository propuestaRepository,
            DonacionResultanteRepository donacionResultanteRepository,
            List<Algoritmo> algoritmos,
            @Value("${matchmaking.prioridad-sub-atendidos.ventana-meses}") int mesesVentanaSubAtendidos
    ) {
        this.mesesVentanaSubAtendidos = mesesVentanaSubAtendidos;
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

    public record ResultadoMatchmaking(int procesadas, int generadas) {
    }

    // Lo corren el job y el admin a demanda; synchronized evita propuestas duplicadas si coinciden
    public synchronized ResultadoMatchmaking ejecutar() {
        List<DonacionResultante> pendientes = resultantesSinPropuesta();
        if (pendientes.isEmpty()) {
            return new ResultadoMatchmaking(0, 0);
        }
        return new ResultadoMatchmaking(pendientes.size(), generarPropuestas(pendientes));
    }

    // A demanda: rehace las propuestas sin resolver para que tomen las necesidades cargadas después
    public synchronized ResultadoMatchmaking recalcular() {
        propuestaRepository.deleteAll(propuestaRepository.buscarPorEstadoYEstadoDonacion(
                EstadoPropuesta.PENDIENTE, EstadoDonacion.EN_DEPOSITO));
        return ejecutar();
    }

    public int generarPropuestas(List<DonacionResultante> resultantes) {
        List<Necesidad> necesidades = necesidadService.obtenerNecesidadesActivas();
        List<EntidadBeneficiaria> entidades = conDonacionesDelTrimestre(
                entidadBeneficiariaService.obtenerEntidades());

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
                        + resultante.getId_donacion_resultante() + ", tipo=" + e.getClass().getSimpleName());
            }
        }
        return generadas;
    }

    // Lo que usa Prioridad a Sub-atendidas: asignaciones recibidas en la ventana, sacadas del historial.
    // Se calcula en cada corrida y queda en memoria: el algoritmo es el único que lo lee
    private List<EntidadBeneficiaria> conDonacionesDelTrimestre(List<EntidadBeneficiaria> entidades) {
        Date desde = Date.from(LocalDate.now().minusMonths(mesesVentanaSubAtendidos)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        Map<UUID, Integer> asignaciones = new HashMap<>();
        for (Object[] fila : propuestaRepository.contarAsignacionesPorEntidadDesde(
                EstadoPropuesta.CONFIRMADA, EstadoDonacion.ASIGNACION_REALIZADA, desde)) {
            asignaciones.put((UUID) fila[0], ((Long) fila[1]).intValue());
        }
        entidades.forEach(entidad -> entidad.setCantidadDonacionesTrimestre(
                asignaciones.getOrDefault(entidad.getId_entidad_beneficiaria(), 0)));
        return entidades;
    }
}
