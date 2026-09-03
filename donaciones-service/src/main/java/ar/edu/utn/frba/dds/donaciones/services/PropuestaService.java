package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignada;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionParaLogistica;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.requests.AsignacionResultado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PropuestaService {

    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final PropuestaRepository propuestaRepository;
    private final DonacionService donacionService;
    private final DonanteRepository donanteRepository;
    private final PublicadorEventosDeNotificacion publicadorEventos;
    private final PublicadorDonacionAsignada publicadorDonacionAsignada;
    private final PublicadorDonacionParaLogistica publicadorDonacionParaLogistica;

    public PropuestaService(
            PropuestaRepository propuestaRepository,
            EntidadBeneficiariaService entidadBeneficiariaService,
            DonacionService donacionService,
            DonanteRepository donanteRepository,
            PublicadorEventosDeNotificacion publicadorEventos,
            PublicadorDonacionAsignada publicadorDonacionAsignada,
            PublicadorDonacionParaLogistica publicadorDonacionParaLogistica
    ) {
        this.propuestaRepository = propuestaRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.donacionService = donacionService;
        this.donanteRepository = donanteRepository;
        this.publicadorEventos = publicadorEventos;
        this.publicadorDonacionAsignada = publicadorDonacionAsignada;
        this.publicadorDonacionParaLogistica = publicadorDonacionParaLogistica;
    }

    public List<PropuestaAsignacion> obtenerPropuestas() {
        return propuestaRepository.obtenerPropuestas();
    }

    public void añadirPropuestas(List<PropuestaAsignacion> propuestas) {
        propuestaRepository.añadirPropuestas(propuestas);
    }

    public AsignacionResultado asignarEntidad(Long idPropuesta, UUID idEntidad) {
        PropuestaAsignacion propuestaAsignacion = propuestaRepository.obtenerPropuestaPorId(idPropuesta);

        validarPropuestaNoAsignada(propuestaAsignacion);
        validarEntidadEsCandidata(propuestaAsignacion, idEntidad);

        EntidadBeneficiaria entidad = entidadBeneficiariaService.obtenerEntidad(idEntidad);

        propuestaAsignacion.propuestaResuelta(entidad);

        Donacion donacion = donacionService.buscarDonacionPorId(
                propuestaAsignacion.getDonacion().getDonacionAsociada().getIdDonacion()
        );

        Donante donante = donanteRepository.getById(
                donacion.getDonanteAsociado().getId()
        );

        // Broker de Notificaciones
        publicarNotificacionEntidad(entidad, propuestaAsignacion);
        DestinatarioNotificacionDTO destinatarioDonante =
                publicarNotificacionDonante(donante, propuestaAsignacion);

        // Broker de Integracion
        publicarEventoIncentivos(
                donante,
                entidad,
                propuestaAsignacion.getDonacion(),
                destinatarioDonante
        );

        publicarEventoLogistica(
                donante,
                entidad,
                propuestaAsignacion.getDonacion(),
                destinatarioDonante
        );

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

        publicadorDonacionAsignada.publicar(evento);
    }

    private void publicarEventoLogistica(
            Donante donante,
            EntidadBeneficiaria entidad,
            DonacionResultante donacion,
            DestinatarioNotificacionDTO destinatarioDonante
    ) {
        Bien bien =
                donacion.getBienADonar() != null
                        ? donacion.getBienADonar().getBien()
                        : null;

        Integer cantidad =
                donacion.getBienADonar() != null
                        ? donacion.getBienADonar().getCantidad()
                        : null;

        Double pesoTotal =
                (bien != null && bien.getPesoKg() != null && cantidad != null)
                        ? bien.getPesoKg() * cantidad
                        : null;

        Double volumenTotal =
                (bien != null && bien.getVolumenM3() != null && cantidad != null)
                        ? bien.getVolumenM3() * cantidad
                        : null;

        DonacionParaLogisticaEventoDTO evento =
                new DonacionParaLogisticaEventoDTO(
                        donacion.getId_donacion_resultante(),
                        bien != null ? bien.getDescripcion() : null,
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

        return donacion
                .getBienADonar()
                .getBien()
                .getSubcategoria()
                .getCategoria()
                .getNombre();
    }

    private Long fechaEpochMillisDe(DonacionResultante donacion) {
        if (donacion.getHistorialEstados() == null
                || donacion.getHistorialEstados().isEmpty()) {
            return null;
        }

        return donacion
                .getHistorialEstados()
                .get(0)
                .getFechaCambio()
                .getTime();
    }

    private void validarPropuestaNoAsignada(PropuestaAsignacion propuesta) {
        if (propuesta.getEstado() == EstadoPropuesta.CONFIRMADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La propuesta ya fue asignada"
            );
        }
    }

    private void validarEntidadEsCandidata(
            PropuestaAsignacion propuesta,
            UUID idEntidad
    ) {
        boolean esCandidata = propuesta
                .getPosiblesRankings()
                .stream()
                .flatMap(ranking -> ranking.getNecesidades().stream())
                .anyMatch(necesidadPuntuada ->
                        idEntidad.equals(
                                necesidadPuntuada
                                        .necesidad()
                                        .getEntidad()
                                        .getId_entidad_beneficiaria()
                        )
                );

        if (!esCandidata) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La entidad elegida no está entre las propuestas para esta donación"
            );
        }
    }

    private void publicarNotificacionEntidad(
            EntidadBeneficiaria entidad,
            PropuestaAsignacion propuesta
    ) {
        EventoNotificacionDTO evento = new EventoNotificacionDTO(
                "donacion.asignada.entidad",
                destinatarioDeEntidad(entidad)
        );

        DonacionResultante donacion = propuesta.getDonacion();

        String descripcionDonacion =
                donacion.getBienADonar().getCantidad()
                        + " x "
                        + donacion.getBienADonar().getBien().getDescripcion();

        evento.agregarDato("donacion", descripcionDonacion);
        evento.agregarDato("entidad", entidad.getRazonSocial());

        publicadorEventos.publicarEventoDeDonaciones(
                "donacion.asignada",
                evento
        );
    }

    private DestinatarioNotificacionDTO publicarNotificacionDonante(
            Donante donante,
            PropuestaAsignacion propuesta
    ) {
        DestinatarioNotificacionDTO destinatario =
                destinatarioDeDonante(donante);

        EventoNotificacionDTO evento = new EventoNotificacionDTO(
                "donacion.asignada.donante",
                destinatario
        );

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
        Contacto contactoPreferido = perfil.getContactoPredeterminado();

        return new DestinatarioNotificacionDTO(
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
        Contacto contactoPreferido = perfil.getContactoPredeterminado();

        return new DestinatarioNotificacionDTO(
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

        return perfil
                .getContactos()
                .stream()
                .filter(contacto -> tipo.equals(contacto.getTipo()))
                .map(Contacto::getContacto)
                .findFirst()
                .orElse(null);
    }

    private String nombreDonante(Donante donante) {
        if (donante.getNombre() != null && !donante.getNombre().isBlank()) {
            return donante.getNombre();
        }

        if (donante.getRazonSocial() != null
                && !donante.getRazonSocial().isBlank()) {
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