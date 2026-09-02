package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignada;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionParaLogistica;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.AsignacionResultado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PropuestaService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final PropuestaRepository propuestaRepository;
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final PublicadorEventosDeNotificacion publicadorEventos;
    private final PublicadorDonacionAsignada publicadorDonacionAsignada;
    private final PublicadorDonacionParaLogistica publicadorDonacionParaLogistica;

    public PropuestaService(
            PropuestaRepository propuestaRepository,
            EntidadBeneficiariaRepository entidadBeneficiariaRepository,
            DonacionRepository donacionRepository,
            DonanteRepository donanteRepository,
            PublicadorEventosDeNotificacion publicadorEventos,
            PublicadorDonacionAsignada publicadorDonacionAsignada,
            PublicadorDonacionParaLogistica publicadorDonacionParaLogistica
    ) {
        this.propuestaRepository = propuestaRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donacionRepository = donacionRepository;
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

        EntidadBeneficiaria entidad = entidadBeneficiariaRepository.findById(idEntidad)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La entidad beneficiaria no fue encontrada"));

        validarEntidadTieneRepresentantes(entidad);

        propuestaAsignacion.propuestaResuelta(entidad);

        Donacion donacion = donacionRepository.findById(
                propuestaAsignacion.getDonacion().getDonacionAsociada().getIdDonacion()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "La donación no fue encontrada"));

        Donante donante = donanteRepository.findById(
                donacion.getDonanteAsociado().getId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "El donante no fue encontrado"));

        // Broker de Notificaciones
        publicarNotificacionEntidad(entidad, propuestaAsignacion);
        DestinatarioNotificacionDTO destinatarioDonante = publicarNotificacionDonante(donante, propuestaAsignacion);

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
        int cantidadTotal = donacion.getBienesADonar() != null ? donacion.getBienesADonar().stream()
                                                                 .mapToInt(b -> b.getCantidad() != null ? b.getCantidad() : 0)
                                                                 .sum() : 0;

        DonacionAsignadaEventoDTO evento = new DonacionAsignadaEventoDTO(
                donante.getId(),
                destinatario,
                donante.getUsuarioBluesky(),
                categoriaNombreDe(donacion),
                cantidadTotal,
                donacion.getEstado() != null ? donacion.getEstado().name() : null,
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
        List<BienADonar> bienes = donacion.getBienesADonar() != null ? donacion.getBienesADonar() : List.of();

        int cantidadTotal = bienes.stream()
                .mapToInt(b -> b.getCantidad() != null ? b.getCantidad() : 0)
                .sum();

        boolean tienePesos = bienes.stream()
                .anyMatch(b -> b.getBien() != null && b.getBien().getPesoKg() != null);

        Double pesoTotal = tienePesos ? bienes.stream()
                                        .filter(b -> b.getBien() != null && b.getBien().getPesoKg() != null && b.getCantidad() != null)
                                        .mapToDouble(b -> b.getBien().getPesoKg() * b.getCantidad())
                                        .sum() : null;

        boolean tieneVolumenes = bienes.stream()
                .anyMatch(b -> b.getBien() != null && b.getBien().getVolumenM3() != null);

        Double volumenTotal = tieneVolumenes ? bienes.stream()
                                               .filter(b -> b.getBien() != null && b.getBien().getVolumenM3() != null && b.getCantidad() != null)
                                               .mapToDouble(b -> b.getBien().getVolumenM3() * b.getCantidad())
                                               .sum() : null;

        String descripcionBienes = bienes.stream()
                .map(b -> b.getBien() != null ? b.getBien().getDescripcion() : null)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(", "));

        if (descripcionBienes.isBlank() && donacion.getSubcategoria() != null) {
            descripcionBienes = donacion.getSubcategoria().getNombre();
        }

        DonacionParaLogisticaEventoDTO evento = new DonacionParaLogisticaEventoDTO(
                donacion.getId_donacion_resultante(),
                descripcionBienes,
                cantidadTotal,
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
        if (donacion.getSubcategoria() == null || donacion.getSubcategoria().getCategoria() == null) {
            return null;
        }
        return donacion.getSubcategoria().getCategoria().getNombre();
    }

    private Long fechaEpochMillisDe(DonacionResultante donacion) {
        if (donacion.getHistorialEstados() == null || donacion.getHistorialEstados().isEmpty()) {
            return null;
        }
        return donacion.getHistorialEstados().get(0).getFechaCambio().getTime();
    }

    private void validarPropuestaNoAsignada(PropuestaAsignacion propuesta) {
        if (propuesta.getEstado() == EstadoPropuesta.CONFIRMADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La propuesta ya fue asignada"
            );
        }
    }

    private void validarEntidadEsCandidata(PropuestaAsignacion propuesta, UUID idEntidad) {
        boolean esCandidata = propuesta.getPosiblesRankings()
                .stream()
                .flatMap(ranking -> ranking.getNecesidades().stream())
                .anyMatch(necesidadPuntuada ->
                        idEntidad.equals(necesidadPuntuada.necesidad().getEntidad().getId_entidad_beneficiaria())
                );

        if (!esCandidata) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La entidad elegida no está entre las propuestas para esta donación"
            );
        }
    }

    private void validarEntidadTieneRepresentantes(EntidadBeneficiaria entidad) {
        if (entidad.getRepresentantes() == null || entidad.getRepresentantes().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La entidad beneficiaria no tiene representantes designados, no es posible notificarle la asignación"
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
        List<BienADonar> bienes = donacion.getBienesADonar() != null ? donacion.getBienesADonar() : List.of();

        int cantidadTotal = bienes.stream()
                .mapToInt(b -> b.getCantidad() != null ? b.getCantidad() : 0)
                .sum();

        String descripcionBienes = bienes.stream()
                .map(b -> b.getBien() != null ? b.getBien().getDescripcion() : null)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(", "));

        if (descripcionBienes.isBlank() && donacion.getSubcategoria() != null) {
            descripcionBienes = donacion.getSubcategoria().getNombre();
        }

        String descripcionDonacion = cantidadTotal + " x " + descripcionBienes;

        evento.agregarDato("donacion", descripcionDonacion);
        evento.agregarDato("entidad", entidad.getRazonSocial());

        publicadorEventos.publicarEventoDeDonaciones("donacion.asignada", evento);
    }

    private DestinatarioNotificacionDTO publicarNotificacionDonante(
            Donante donante,
            PropuestaAsignacion propuesta
    ) {
        DestinatarioNotificacionDTO destinatario = destinatarioDeDonante(donante);

        EventoNotificacionDTO evento = new EventoNotificacionDTO(
                "donacion.asignada.donante",
                destinatario
        );

        evento.agregarDato("entidad", propuesta.getEntidadFinal().getRazonSocial());

        publicadorEventos.publicarEventoDeDonaciones("donacion.asignada", evento);

        return destinatario;
    }

    private DestinatarioNotificacionDTO destinatarioDeDonante(Donante donante) {
        PerfilDeContacto perfil = donante.getPerfilDeContacto();
        Contacto contactoPreferido = perfil.getContactoPredeterminado();

        return new DestinatarioNotificacionDTO(
                nombreDonante(donante),
                contactoPorTipo(perfil, TipoContacto.EMAIL),
                contactoPorTipo(perfil, TipoContacto.SMS),
                contactoPorTipo(perfil, TipoContacto.WHATSAPP),
                contactoPreferido != null ? contactoPreferido.getTipo().name() : null
        );
    }

    private DestinatarioNotificacionDTO destinatarioDeEntidad(EntidadBeneficiaria entidad) {
        Representante representante = null;
        if (entidad.getRepresentantes() != null && !entidad.getRepresentantes().isEmpty()) {
            representante = entidad.getRepresentantes().get(0);
        }

        PerfilDeContacto perfil = null;
        if (representante != null) {
            perfil = representante.getMedioContacto();
        }

        Contacto contactoPreferido = null;
        if (perfil != null) {
            contactoPreferido = perfil.getContactoPredeterminado();
        }

        return new DestinatarioNotificacionDTO(
                entidad.getRazonSocial(),
                contactoPorTipo(perfil, TipoContacto.EMAIL),
                contactoPorTipo(perfil, TipoContacto.SMS),
                contactoPorTipo(perfil, TipoContacto.WHATSAPP),
                contactoPreferido != null ? contactoPreferido.getTipo().name() : null
        );
    }

    private String contactoPorTipo(PerfilDeContacto perfil, TipoContacto tipo) {
        if (perfil == null || perfil.getContactos() == null) {
            return null;
        }

        return perfil.getContactos()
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

        if (donante.getRazonSocial() != null && !donante.getRazonSocial().isBlank()) {
            return donante.getRazonSocial();
        }

        return "Donante";
    }
}