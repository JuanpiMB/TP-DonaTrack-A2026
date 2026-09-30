package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.common.eventos.*;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
/*import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.TransicionInvalidaException;*/
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.TransicionInvalidaException;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.TransicionadorEstados;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.dto.PropuestaAsignacionDTO;
import ar.edu.utn.frba.dds.donaciones.events.DonacionAsignadaEvent;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionParaLogistica;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.AsignacionResultado;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class PropuestaService {

    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final PropuestaRepository propuestaRepository;
    private final DonacionService donacionService;
    private final DonanteRepository donanteRepository;
    private final PublicadorEventosDeNotificacion publicadorEventos;
    private final ApplicationEventPublisher eventPublisher;
    private final PublicadorDonacionParaLogistica publicadorDonacionParaLogistica;
    private final TransicionadorEstados transicionador;

    public PropuestaService(
            PropuestaRepository propuestaRepository,
            EntidadBeneficiariaService entidadBeneficiariaService,
            DonacionService donacionService,
            DonanteRepository donanteRepository,
            PublicadorEventosDeNotificacion publicadorEventos,
            ApplicationEventPublisher eventPublisher,
            PublicadorDonacionParaLogistica publicadorDonacionParaLogistica,
            TransicionadorEstados transicionador
    ) {
        this.propuestaRepository = propuestaRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.donacionService = donacionService;
        this.donanteRepository = donanteRepository;
        this.publicadorEventos = publicadorEventos;
        this.eventPublisher = eventPublisher;
        this.publicadorDonacionParaLogistica = publicadorDonacionParaLogistica;
        this.transicionador = transicionador;
    }

    // El mapeo a DTO se hace dentro de la transacción: entidadFinal y donacion son LAZY
    // y fuera de la sesión de Hibernate no se pueden inicializar.
    @Transactional(readOnly = true)
    public List<PropuestaAsignacionDTO> obtenerPropuestas() {
        return propuestaRepository.findAll().stream()
                .map(this::aPropuestaAsignacionDTO)
                .toList();
    }

    private PropuestaAsignacionDTO aPropuestaAsignacionDTO(PropuestaAsignacion propuesta) {
        EntidadBeneficiaria entidadFinal = propuesta.getEntidadFinal();

        return new PropuestaAsignacionDTO(
                propuesta.getId_propuesta(),
                propuesta.getDonacion().getId_donacion_resultante(),
                propuesta.getEstado(),
                propuesta.getPosiblesRankings(),
                entidadFinal != null ? entidadFinal.getId_entidad_beneficiaria() : null,
                entidadFinal != null ? entidadFinal.getRazonSocial() : null
        );
    }

    @Transactional
    public List<PropuestaAsignacion> obtenerPropuestasPorIdDonacion(UUID idDonacionResultante) {
        return propuestaRepository.findByIdDonacionResultante(idDonacionResultante);
    }

    @Transactional
    public void añadirPropuestas(List<PropuestaAsignacion> propuestas) {
        propuestaRepository.saveAll(propuestas);
    }

    @Transactional // Garantiza que los cambios de estado e historial se persistan atómicamente
    public AsignacionResultado asignarEntidad(UUID idPropuesta, UUID idEntidad) {
        PropuestaAsignacion propuestaAsignacion = propuestaRepository.encontrarPropuestaPorId(idPropuesta);

        validarPropuestaNoAsignada(propuestaAsignacion);
        validarEntidadEsCandidata(propuestaAsignacion, idEntidad);

        EntidadBeneficiaria entidad = entidadBeneficiariaService.obtenerEntidad(idEntidad);
        validarEntidadTieneRepresentantes(entidad); // Invocación agregada para evitar IndexOutOfBounds

        try {
            propuestaAsignacion.propuestaResuelta(entidad);
        } catch (TransicionInvalidaException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
        }

        transicionador.transicionar(propuestaAsignacion.getDonacion(), EstadoDonacion.ASIGNACION_REALIZADA, null, "Asignación confirmada por propuesta");

        Donacion donacion = donacionService.buscarDonacionPorId(
                propuestaAsignacion.getDonacion().getDonacionAsociada().getIdDonacion()
        );

        // Búsqueda segura reemplazando el deprecado getById
        Donante donante = donanteRepository.findById(donacion.getDonanteAsociado().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donante no encontrado"));

        // Broker de Notificaciones (Eventos de Dominio / Notificación)
        publicarNotificacionEntidad(entidad, propuestaAsignacion);
        DestinatarioNotificacionDTO destinatarioDonante =
                publicarNotificacionDonante(donante, propuestaAsignacion);

        // Broker de Integración
        publicarEventoIncentivos(donante, entidad, propuestaAsignacion.getDonacion(), destinatarioDonante);
        publicarEventoLogistica(donante, entidad, propuestaAsignacion.getDonacion(), destinatarioDonante);

        return new AsignacionResultado(
                donante.getId(),
                destinatarioDonante,
                propuestaAsignacion.getDonacion(),
                donante.getUsuarioBluesky()
        );
    }


    private void publicarEventoIncentivos(
            Donante donante,
            EntidadBeneficiaria entidad,
            DonacionResultante donacion,
            DestinatarioNotificacionDTO destinatario
    ) {
        DonacionAsignadaEventoDTO evento = new DonacionAsignadaEventoDTO(
                donacion.getId_donacion_resultante(),
                donante.getId(),
                destinatario,
                donante.getUsuarioBluesky(),
                categoriaNombreDe(donacion),
                donacion.getBienADonar() != null
                        ? donacion.getBienADonar().getCantidad()
                        : null,
                donacion.getEstado() != null
                        ? donacion.getEstado().name()
                        : null,
                fechaEpochMillisDe(donacion),
                entidad.getId_entidad_beneficiaria()
        );

        eventPublisher.publishEvent(new DonacionAsignadaEvent(evento));
    }

    private void publicarEventoLogistica(
            Donante donante,
            EntidadBeneficiaria entidad,
            DonacionResultante donacion,
            DestinatarioNotificacionDTO destinatarioDonante
    ) {
        BienADonar bienADonar = donacion.getBienADonar();

        String descripcion = (bienADonar != null && bienADonar.getBien() != null)
                ? bienADonar.getBien().getDescripcion() : null;
        Integer cantidad = (bienADonar != null) ? bienADonar.getCantidad() : null;

        // Delegación de cálculos
        Double pesoTotal = (bienADonar != null && bienADonar.getBien() != null && bienADonar.getBien().getPesoKg() != null && cantidad != null)
                ? bienADonar.getBien().getPesoKg() * cantidad : null;

        Double volumenTotal = (bienADonar != null && bienADonar.getBien() != null && bienADonar.getBien().getVolumenM3() != null && cantidad != null)
                ? bienADonar.getBien().getVolumenM3() * cantidad : null;

        DonacionParaLogisticaEventoDTO evento = new DonacionParaLogisticaEventoDTO(
                donacion.getId_donacion_resultante(),
                descripcion,
                cantidad,
                pesoTotal,
                volumenTotal,
                entidad.getId_entidad_beneficiaria(),
                entidad.getRazonSocial(),
                entidad.getDireccion(),
                entidad.getLatitud(),
                entidad.getLongitud(),
                destinatarioDeEntidad(entidad),
                donante.getId(),
                destinatarioDonante
        );

        publicadorDonacionParaLogistica.publicar(evento);
    }

    private String categoriaNombreDe(DonacionResultante donacion) {
        if (donacion.getBienADonar() == null
                || donacion.getBienADonar().getBien() == null
                || donacion.getBienADonar().getBien().getSubcategoria() == null
                || donacion.getBienADonar().getBien().getSubcategoria().getCategoria() == null) {
            return null;
        }

        return donacion.getBienADonar().getBien().getSubcategoria().getCategoria().getNombre();
    }

    private Long fechaEpochMillisDe(DonacionResultante donacion) {
        if (donacion.getDonacionAsociada() == null
                || donacion.getDonacionAsociada().getFechaDonacion() == null) {
            return null;
        }

        return donacion.getDonacionAsociada()
                .getFechaDonacion()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
    }

    private void validarPropuestaNoAsignada(PropuestaAsignacion propuesta) {
        if (propuesta.getEstado() == EstadoPropuesta.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La propuesta ya fue asignada");
        }
    }

    private void validarEntidadEsCandidata(PropuestaAsignacion propuesta, UUID idEntidad) {
        boolean esCandidata = propuesta.getPosiblesRankings().stream()
                .flatMap(ranking -> ranking.getNecesidades().stream())
                .anyMatch(np -> np.idEntidad() != null && idEntidad.equals(np.idEntidad()));

        if (!esCandidata) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La entidad elegida no está entre las propuestas para esta donación"
            );
        }
    }

    private void publicarNotificacionEntidad(EntidadBeneficiaria entidad, PropuestaAsignacion propuesta) {
        EventoNotificacionDTO evento = new EventoNotificacionDTO(
                "donacion.asignada.entidad",
                destinatarioDeEntidad(entidad)
        );

        DonacionResultante donacion = propuesta.getDonacion();
        String descripcionDonacion = donacion.getBienADonar().getCantidad()
                + " x "
                + donacion.getBienADonar().getBien().getDescripcion();

        evento.agregarDato("donacion", descripcionDonacion);
        evento.agregarDato("entidad", entidad.getRazonSocial());

        publicadorEventos.publicarEventoDeDonaciones(
                "donacion.asignada",
                evento
        );
    }

    private DestinatarioNotificacionDTO publicarNotificacionDonante(Donante donante, PropuestaAsignacion propuesta) {
        DestinatarioNotificacionDTO destinatario = destinatarioDeDonante(donante);
        EventoNotificacionDTO evento = new EventoNotificacionDTO("donacion.asignada.donante", destinatario);

        evento.agregarDato(
                "entidad",
                propuesta.getEntidadFinal().getRazonSocial()
        );

        publicadorEventos.publicarEventoDeDonaciones(
                "donacion.asignada",
                evento
        );

        return destinatario;
    }

    private DestinatarioNotificacionDTO destinatarioDeDonante(
            Donante donante
    ) {
        PerfilDeContacto perfil = donante.getPerfilDeContacto();
        Contacto contactoPreferido = (perfil != null) ? perfil.getContactoPredeterminado() : null;

        return new DestinatarioNotificacionDTO(
                donante.getId(),
                nombreDonante(donante),
                contactoPorTipo(perfil, TipoContacto.EMAIL),
                contactoPorTipo(perfil, TipoContacto.SMS),
                contactoPorTipo(perfil, TipoContacto.WHATSAPP),
                contactoPreferido != null
                        ? contactoPreferido.getTipo().name()
                        : null
        );
    }

    private DestinatarioNotificacionDTO destinatarioDeEntidad(
            EntidadBeneficiaria entidad
    ) {
        Representante representante = entidad.getRepresentantes().get(0);
        PerfilDeContacto perfil = representante.getMedioContacto();
        Contacto contactoPreferido = (perfil != null) ? perfil.getContactoPredeterminado() : null;

        return new DestinatarioNotificacionDTO(
                entidad.getId_entidad_beneficiaria(),
                entidad.getRazonSocial(),
                contactoPorTipo(perfil, TipoContacto.EMAIL),
                contactoPorTipo(perfil, TipoContacto.SMS),
                contactoPorTipo(perfil, TipoContacto.WHATSAPP),
                contactoPreferido != null
                        ? contactoPreferido.getTipo().name()
                        : null
        );
    }

    private String contactoPorTipo(
            PerfilDeContacto perfil,
            TipoContacto tipo
    ) {
        if (perfil == null || perfil.getContactos() == null) {
            return null;
        }

        return perfil.getContactos().stream()
                .filter(contacto -> tipo.equals(contacto.getTipo()))
                .map(Contacto::getContacto)
                .findFirst()
                .orElse(null);
    }

    private String nombreDonante(Donante donante) {
        if (donante.getNombre() != null && !donante.getNombre().isBlank()) {
            return donante.getNombre();
        }
        if (donante.getRazonSocial() != null && !donante.getRazonSocial().isBlank()) {
            return donante.getRazonSocial();
        }
        return "Donante";
    }

    private void validarEntidadTieneRepresentantes(EntidadBeneficiaria entidad) {
        if (entidad.getRepresentantes() == null || entidad.getRepresentantes().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La entidad beneficiaria no tiene representantes designados, no es posible notificarle la asignación"
            );
        }
    }
}