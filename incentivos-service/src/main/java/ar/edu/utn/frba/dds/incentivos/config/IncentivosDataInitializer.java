package ar.edu.utn.frba.dds.incentivos.config;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCompletitud;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionDonacionesExitosas;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionHabilDonador;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionRacha;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class IncentivosDataInitializer implements CommandLineRunner {

    private final MisionRepository misionRepository;

    public IncentivosDataInitializer(
            MisionRepository misionRepository
    ) {
        this.misionRepository = misionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (misionRepository.obtenerCategoriaInicial().isPresent()) {
            return;
        }

        Categoria colaborador =
                new Categoria("Colaborador", 1);

        Categoria sostenedor =
                new Categoria("Sostenedor", 2);

        Categoria transformador =
                new Categoria("Transformador", 3);

        configurarMisionesColaborador(colaborador);
        configurarMisionesSostenedor(sostenedor);
        configurarMisionesTransformador(transformador);

        misionRepository.guardarCategoria(colaborador);
        misionRepository.guardarCategoria(sostenedor);
        misionRepository.guardarCategoria(transformador);

        System.out.println(
                "[INCENTIVOS] Categorías, misiones e insignias inicializadas."
        );
    }

    private void configurarMisionesColaborador(
            Categoria categoria
    ) {

        Insignia insigniaPrimeraDonacion =
                new Insignia(
                        "primera-donacion",
                        "Primera donación",
                        "Reconocimiento por registrar la primera donación."
                );

        MisionHabilDonador primeraDonacion =
                new MisionHabilDonador(
                        "Primera donación",
                        "Primera donación",
                        "Registrá tu primera donación en el depósito.",
                        categoria,
                        insigniaPrimeraDonacion,
                        1,
                        0
                );

        Insignia insigniaHabilDonador =
                new Insignia(
                        "habil-donador-20",
                        "Hábil donador",
                        "Reconocimiento por realizar una donación de más de 20 bienes."
                );

        MisionHabilDonador habilDonador =
                new MisionHabilDonador(
                        "Hábil donador",
                        "Hábil donador",
                        "Registrá una donación de más de 20 bienes en una sola entrega.",
                        categoria,
                        insigniaHabilDonador,
                        1,
                        20
                );

        categoria.agregarMision(primeraDonacion);
        categoria.agregarMision(habilDonador);
    }

    private void configurarMisionesSostenedor(
            Categoria categoria
    ) {

        Insignia insigniaTresCategorias =
                new Insignia(
                        "tres-categorias",
                        "Tres categorías",
                        "Reconocimiento por donar bienes de tres categorías distintas."
                );

        MisionCompletitud tresCategorias =
                new MisionCompletitud(
                        "Tres categorías",
                        "Tres categorías",
                        "Doná bienes de 3 categorías distintas.",
                        categoria,
                        insigniaTresCategorias,
                        3,
                        Set.of()
                );

        Insignia insigniaRachaTres =
                new Insignia(
                        "racha-3-meses",
                        "Racha de 3 meses",
                        "Reconocimiento por donar durante tres meses consecutivos."
                );

        MisionRacha rachaTresMeses =
                new MisionRacha(
                        "Racha de 3 meses",
                        "Racha de 3 meses",
                        "Registrá al menos una donación por mes durante 3 meses seguidos.",
                        categoria,
                        insigniaRachaTres,
                        3,
                        3
                );

        Insignia insigniaDiezEntregas =
                new Insignia(
                        "10-entregas-exitosas",
                        "10 entregas exitosas",
                        "Reconocimiento por alcanzar diez donaciones entregadas exitosamente."
                );

        MisionDonacionesExitosas diezEntregas =
                new MisionDonacionesExitosas(
                        "10 entregas exitosas",
                        "10 entregas exitosas",
                        "Lográ que 10 de tus donaciones sean recibidas por una entidad beneficiaria.",
                        categoria,
                        insigniaDiezEntregas,
                        10,
                        10
                );

        Insignia insigniaRachaSeis =
                new Insignia(
                        "racha-6-meses",
                        "Racha de 6 meses",
                        "Reconocimiento por donar durante seis meses consecutivos."
                );

        MisionRacha rachaSeisMeses =
                new MisionRacha(
                        "Racha de 6 meses",
                        "Racha de 6 meses",
                        "Registrá al menos una donación por mes durante 6 meses seguidos.",
                        categoria,
                        insigniaRachaSeis,
                        6,
                        6
                );

        Insignia insigniaGranDonacion =
                new Insignia(
                        "gran-donacion",
                        "Gran donación",
                        "Reconocimiento por realizar una donación de más de 100 bienes."
                );

        MisionHabilDonador granDonacion =
                new MisionHabilDonador(
                        "Gran donación",
                        "Gran donación",
                        "Registrá una donación de más de 100 bienes en una sola entrega.",
                        categoria,
                        insigniaGranDonacion,
                        1,
                        100
                );

        categoria.agregarMision(tresCategorias);
        categoria.agregarMision(rachaTresMeses);
        categoria.agregarMision(diezEntregas);
        categoria.agregarMision(rachaSeisMeses);
        categoria.agregarMision(granDonacion);
    }

    private void configurarMisionesTransformador(
            Categoria categoria
    ) {

        Insignia insigniaRachaDoce =
                new Insignia(
                        "racha-12-meses",
                        "Racha de 12 meses",
                        "Reconocimiento por donar durante doce meses consecutivos."
                );

        MisionRacha rachaDoceMeses =
                new MisionRacha(
                        "Racha de 12 meses",
                        "Racha de 12 meses",
                        "Registrá al menos una donación por mes durante un año entero.",
                        categoria,
                        insigniaRachaDoce,
                        12,
                        12
                );

        Insignia insigniaCincoCategorias =
                new Insignia(
                        "cinco-categorias",
                        "Cinco categorías",
                        "Reconocimiento por donar bienes de cinco categorías distintas."
                );

        MisionCompletitud cincoCategorias =
                new MisionCompletitud(
                        "Cinco categorías",
                        "Cinco categorías",
                        "Doná bienes de 5 categorías distintas.",
                        categoria,
                        insigniaCincoCategorias,
                        5,
                        Set.of()
                );

        Insignia insigniaCincuentaEntregas =
                new Insignia(
                        "50-entregas-exitosas",
                        "50 entregas exitosas",
                        "Reconocimiento por alcanzar cincuenta donaciones entregadas exitosamente."
                );

        MisionDonacionesExitosas cincuentaEntregas =
                new MisionDonacionesExitosas(
                        "50 entregas exitosas",
                        "50 entregas exitosas",
                        "Lográ que 50 de tus donaciones sean recibidas por una entidad beneficiaria.",
                        categoria,
                        insigniaCincuentaEntregas,
                        50,
                        50
                );

        categoria.agregarMision(rachaDoceMeses);
        categoria.agregarMision(cincoCategorias);
        categoria.agregarMision(cincuentaEntregas);
    }
}