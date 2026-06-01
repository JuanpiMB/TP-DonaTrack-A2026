package ar.edu.utn.frba.dds;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EnDeposito;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.jobs.AsignacionJob;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.donaciones.services.MatchmakingService;
import ar.edu.utn.frba.dds.donaciones.services.PropuestaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsignacionJobTest {

    private DonacionRepository donacionRepository;
    private PropuestaRepository propuestaRepository;
    private AsignacionJob asignacionJob;

    private Subcategoria subcategoria;

    @BeforeEach
    void setUp() {
        donacionRepository = new DonacionRepository();
        EntidadBeneficiariaRepository entidadRepository = new EntidadBeneficiariaRepository();
        NecesidadRepository necesidadRepository = new NecesidadRepository();
        propuestaRepository = new PropuestaRepository();

        PropuestaService propuestaService = new PropuestaService(propuestaRepository);
        MatchmakingService matchmakingService =
                new MatchmakingService(entidadRepository, necesidadRepository, propuestaService);
        asignacionJob = new AsignacionJob(donacionRepository, matchmakingService);

        // Subcategoría compartida: la donación, la necesidad y el bien pedido deben coincidir.
        subcategoria = new Subcategoria();
        subcategoria.setNombre("Arroz");

        // --- Entidad beneficiaria con una necesidad compatible ---
        Necesidad necesidad = crearNecesidad(1L, 1L);
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(3L,
                "Comedor Los Pinos",
                "Av. Siempreviva 742",
                new ArrayList<>(List.of(necesidad)),
                new ArrayList<>()
        );
        entidad.setIdEntidadBeneficiaria(1L);
        entidad.setCantidadDonacionesTrimestre(2);

        entidadRepository.guardarEntidad(entidad);
        necesidadRepository.guardarNecesidad(necesidad);
    }

    @Test
    @DisplayName("Genera una propuesta PENDIENTE por cada bien de una donación en depósito")
    void generaPropuestasParaDonacionEnDeposito() {
        donacionRepository.guardarDonacion(crearDonacionEnDeposito(100L));

        asignacionJob.ejecutarAsignacion();

        List<PropuestaAsignacion> propuestas = propuestaRepository.obtenerPropuestas();
        assertFalse(propuestas.isEmpty(), "El job debería haber generado al menos una propuesta");
        assertEquals(1, propuestas.size(), "Debe haber una propuesta por cada bien donado");

        PropuestaAsignacion propuesta = propuestas.get(0);
        assertEquals(EstadoPropuesta.PENDIENTE, propuesta.getEstado());
        assertEquals(2, propuesta.getPosiblesRankings().size(),
                "Deben correr los dos algoritmos (Compatibilidad y Sub-atendidos)");
        assertTrue(
                propuesta.getPosiblesRankings().stream()
                        .anyMatch(r -> !r.getNecesidades().isEmpty()),
                "Al menos un algoritmo debe rankear la necesidad compatible"
        );
    }

    @Test
    @DisplayName("No genera propuestas si no hay donaciones en depósito")
    void noGeneraPropuestasSinDonaciones() {
        asignacionJob.ejecutarAsignacion();

        assertTrue(propuestaRepository.obtenerPropuestas().isEmpty(),
                "Sin donaciones pendientes no debería generarse ninguna propuesta");
    }

    // ----------------------------- helpers -----------------------------

    private Donacion crearDonacionEnDeposito(Long id) {
        Bien bien = new Bien();
        bien.setDescripcion("Arroz blanco 1kg");
        bien.setUnidad("kg");
        bien.setSubcategoria(subcategoria);
        bien.setEsPerecedero(false);

        DonacionResultante resultante = new DonacionResultante(
                bien,
                10,
                false,
                LocalDate.now().plusDays(30),
                new EnDeposito("En depósito"),
                new ArrayList<>()
        );

        return new Donacion(id, 1L, new ArrayList<>(List.of(resultante)));
    }

    private Necesidad crearNecesidad(Long id, Long idEntidad) {
        Bien bienSolicitado = new Bien();
        bienSolicitado.setDescripcion("Arroz");
        bienSolicitado.setSubcategoria(subcategoria);

        BienPedido bienPedido = new BienPedido();
        bienPedido.setBienSolicitado(bienSolicitado);
        bienPedido.setCantidadSolicitada(10);

        Necesidad necesidad = new Necesidad();
        necesidad.setId(id);
        necesidad.setIdEntidad(idEntidad);
        necesidad.setDescripcion("Arroz para el comedor");
        necesidad.setSubcategoria(subcategoria);
        necesidad.setBienesPedidos(new ArrayList<>(List.of(bienPedido)));
        necesidad.setEsExtraordinaria(false);
        return necesidad;
    }
}
