package ar.edu.utn.frba.dds.donaciones.config;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.*;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionHabilDonador;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosDePruebaSeeder implements CommandLineRunner {

  private static final String TELEFONO_REPRESENTANTE = "+541124943277";

  private static final Long ID_ENTIDAD = 1L;
  private static final Long ID_DONACION = 100L;
  private static final Long ID_DONANTE = 31L;

  private final EntidadBeneficiariaRepository entidadRepository;
  private final NecesidadRepository necesidadRepository;
  private final DonacionRepository donacionRepository;
  private final MisionRepository misionRepository;

  public DatosDePruebaSeeder(EntidadBeneficiariaRepository entidadRepository,
                             NecesidadRepository necesidadRepository,
                             DonacionRepository donacionRepository,
                             MisionRepository misionRepository) {
    this.entidadRepository = entidadRepository;
    this.necesidadRepository = necesidadRepository;
    this.donacionRepository = donacionRepository;
    this.misionRepository = misionRepository;
  }

  @Override
  public void run(String... args) {
    Subcategoria subcategoria = new Subcategoria();
    subcategoria.setNombre("Arroz");

    Necesidad necesidad = crearNecesidad(subcategoria);
    Representante representante = new Representante("Ana Pérez", new Date(), "30111222");
    representante.setMedioContacto(perfilSms(TELEFONO_REPRESENTANTE));
    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
            ID_ENTIDAD, "Comedor Los Pinos", "Av. Siempreviva 742",
            new ArrayList<>(List.of(necesidad)), new ArrayList<>(List.of(representante)));
    entidad.setCantidadDonacionesTrimestre(2);
    entidadRepository.guardarEntidad(entidad);
    necesidadRepository.guardarNecesidad(necesidad);

    Bien bienSolicitado2 = new Bien();
    bienSolicitado2.setDescripcion("Arroz");
    bienSolicitado2.setSubcategoria(subcategoria);

    BienPedido bienPedido2 = new BienPedido();
    bienPedido2.setBienSolicitado(bienSolicitado2);
    bienPedido2.setCantidadSolicitada(10);

    Necesidad necesidad2 = new Necesidad();
    necesidad2.setId(2L);
    necesidad2.setIdEntidad(2L);
    necesidad2.setDescripcion("Arroz para el merendero");
    necesidad2.setSubcategoria(subcategoria);
    necesidad2.setBienesPedidos(new ArrayList<>(List.of(bienPedido2)));
    necesidad2.setEsExtraordinaria(false);

    EntidadBeneficiaria entidad2 = new EntidadBeneficiaria(
            2L, "Merendero El Abrazo", "Pasaje Sur 456",
            new ArrayList<>(List.of(necesidad2)), new ArrayList<>(List.of(representante)));
    entidad2.setCantidadDonacionesTrimestre(0);
    entidadRepository.guardarEntidad(entidad2);
    necesidadRepository.guardarNecesidad(necesidad2);

    Bien bien = new Bien();
    bien.setDescripcion("Arroz blanco 1kg");
    bien.setUnidad("kg");
    bien.setSubcategoria(subcategoria);
    bien.setEsPerecedero(false);

    BienADonar bienADonar = new BienADonar(bien, 3, false,LocalDate.now().plusDays(30));

    DonacionResultante resultante = new DonacionResultante(
            ID_DONACION, bienADonar, EstadoDonacion.EN_DEPOSITO, new ArrayList<>());

    Donacion donacion =  new Donacion(ID_DONACION, ID_DONANTE, new ArrayList<>(List.of(bienADonar)));
    donacion.getDonacionesResultantes().add(resultante);
    donacionRepository.guardarDonacion(donacion);

    // Misión + progreso del donante
    Mision mision = new MisionHabilDonador(
            "Hábil Donador", "habil", "Donar más de 5 bienes en una donación",
            new Categoria("Bronce", 1), new Insignia("INS-1", "Donador Hábil", "Primera gran donación"),
            1, 5);
    misionRepository.guardarProgreso(new ProgresoMision(mision, ID_DONANTE));

    System.out.println("✅ [SEEDER] Datos cargados: entidad " + ID_ENTIDAD
            + ", donante " + ID_DONANTE + ", donación " + ID_DONACION + " + misión 'Hábil Donador'.");
  }

  private PerfilDeContacto perfilSms(String telefono) {
    Contacto contacto = new Contacto(telefono, TipoContacto.SMS);
    return new PerfilDeContacto(new ArrayList<>(List.of(contacto)), contacto);
  }

  private Necesidad crearNecesidad(Subcategoria subcategoria) {
    Bien bienSolicitado = new Bien();
    bienSolicitado.setDescripcion("Arroz");
    bienSolicitado.setSubcategoria(subcategoria);

    BienPedido bienPedido = new BienPedido();
    bienPedido.setBienSolicitado(bienSolicitado);
    bienPedido.setCantidadSolicitada(10);

    Necesidad necesidad = new Necesidad();
    necesidad.setId(1L);
    necesidad.setIdEntidad(ID_ENTIDAD);
    necesidad.setDescripcion("Arroz para el comedor");
    necesidad.setSubcategoria(subcategoria);
    necesidad.setBienesPedidos(new ArrayList<>(List.of(bienPedido)));
    necesidad.setEsExtraordinaria(false);
    return necesidad;
  }
}