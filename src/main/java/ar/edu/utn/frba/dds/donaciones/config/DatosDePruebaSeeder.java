package ar.edu.utn.frba.dds.donaciones.config;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EnDeposito;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.dds.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.dds.incentivos.models.entities.Mision;
import ar.edu.utn.frba.dds.incentivos.models.entities.MisionHabilDonador;
import ar.edu.utn.frba.dds.incentivos.models.entities.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga datos de prueba al arrancar para poder ejercitar por Postman el flujo
 * asignación → evaluación de misiones → notificaciones. Borralo (o anotalo con un @Profile)
 * cuando tengas persistencia / no quieras que corra siempre.
 */
@Component
public class DatosDePruebaSeeder implements CommandLineRunner {

  // ⚠️ REEMPLAZÁ por TU teléfono real en formato E.164 (ej: +54911XXXXXXXX) para recibir los SMS por Twilio.
  private static final String TELEFONO_PRUEBA = "+5491100000000";

  private static final Long ID_ENTIDAD = 1L;
  private static final Long ID_DONACION = 100L;
  private static final Long ID_DONANTE = 50L;

  private final EntidadBeneficiariaRepository entidadRepository;
  private final NecesidadRepository necesidadRepository;
  private final DonanteRepository donanteRepository;
  private final DonacionRepository donacionRepository;
  private final MisionRepository misionRepository;

  public DatosDePruebaSeeder(EntidadBeneficiariaRepository entidadRepository,
                             NecesidadRepository necesidadRepository,
                             DonanteRepository donanteRepository,
                             DonacionRepository donacionRepository,
                             MisionRepository misionRepository) {
    this.entidadRepository = entidadRepository;
    this.necesidadRepository = necesidadRepository;
    this.donanteRepository = donanteRepository;
    this.donacionRepository = donacionRepository;
    this.misionRepository = misionRepository;
  }

  @Override
  public void run(String... args) {
    Subcategoria subcategoria = new Subcategoria();
    subcategoria.setNombre("Arroz");

    // --- Entidad con representante contactable + necesidad compatible ---
    Necesidad necesidad = crearNecesidad(subcategoria);
    Representante representante = new Representante("Ana Pérez", new Date(), "30111222");
    representante.setMedioContacto(perfilSms(TELEFONO_PRUEBA));
    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
        ID_ENTIDAD, "Comedor Los Pinos", "Av. Siempreviva 742",
        new ArrayList<>(List.of(necesidad)), new ArrayList<>(List.of(representante)));
    entidad.setCantidadDonacionesTrimestre(2);
    entidadRepository.guardarEntidad(entidad);
    necesidadRepository.guardarNecesidad(necesidad);

    // --- Donante dueño de la donación (su contacto predeterminado recibe las notificaciones) ---
    Donante donante = new Donante("Juan Donante", perfilSms(TELEFONO_PRUEBA), ID_DONANTE);
    donanteRepository.guardarDonante(donante);

    // --- Donación EN DEPÓSITO (cantidad 10, subcategoría Arroz → la toma el AsignacionJob) ---
    Bien bien = new Bien();
    bien.setDescripcion("Arroz blanco 1kg");
    bien.setUnidad("kg");
    bien.setSubcategoria(subcategoria);
    bien.setEsPerecedero(false);
    DonacionResultante resultante = new DonacionResultante(
        ID_DONACION, bien, 10, false, LocalDate.now().plusDays(30),
        new EnDeposito("En depósito"), new ArrayList<>());
    donacionRepository.guardarDonacion(
        new Donacion(ID_DONACION, ID_DONANTE, new ArrayList<>(List.of(resultante))));

    // --- Misión "Hábil Donador" + progreso del donante (se completa con 1 donación de > 5 bienes) ---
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
