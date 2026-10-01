package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.actividad.ActividadDonacion;
import ar.edu.utn.frba.dds.incentivos.domain.donaciones.DonacionEvaluable;
import ar.edu.utn.frba.dds.incentivos.domain.donaciones.ItemEvaluable;
import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionDonacionesExitosas;
import ar.edu.utn.frba.dds.incentivos.repositories.ActividadDonacionRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.DonanteRepository;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistroActividadService {

    private final ActividadDonacionRepository actividadDonacionRepository;
    private final DonanteRepository donanteRepository;
    private final MisionesService misionesService;

    public RegistroActividadService(
            ActividadDonacionRepository actividadDonacionRepository,
            DonanteRepository donanteRepository,
            MisionesService misionesService
    ) {
        this.actividadDonacionRepository = actividadDonacionRepository;
        this.donanteRepository = donanteRepository;
        this.misionesService = misionesService;
    }

    @Transactional
    public void registrar(DonacionAsignadaEventoDTO evento) {

        validarEvento(evento);

        obtenerOCrearDonante(
                evento.getDonanteId()
        );

        Optional<ActividadDonacion> actividadExistente =
                actividadDonacionRepository.obtenerPorDonacionId(
                        evento.getDonacionId()
                );

        if (actividadExistente.isPresent()) {

            ActividadDonacion actividad =
                    actividadExistente.get();

            String estadoAnterior =
                    actividad.getEstado();

            actualizarActividad(
                    actividad,
                    evento
            );

            evaluarEntregaSiCorresponde(
                    evento,
                    estadoAnterior
            );

            System.out.println(
                    "[INCENTIVOS] Evento de donación ya procesado."
                            + " Se actualizó la actividad."
                            + " donacionId="
                            + evento.getDonacionId()
                            + ", estadoAnterior="
                            + estadoAnterior
                            + ", estadoNuevo="
                            + evento.getEstado()
            );

            return;
        }

        // Las misiones ya no se evalúan al asignar: se evalúan al registrar la donación
        // (ver registrarDonacion). Acá solo se registra la actividad.
        crearActividad(evento);

        System.out.println(
                "[INCENTIVOS] Nueva actividad procesada."
                        + " donacionId="
                        + evento.getDonacionId()
                        + ", donanteId="
                        + evento.getDonanteId()
        );
    }

    private void evaluarEntregaSiCorresponde(
            DonacionAsignadaEventoDTO evento,
            String estadoAnterior
    ) {

        boolean yaEstabaEntregada =
                "ENTREGADA".equalsIgnoreCase(
                        estadoAnterior
                );

        boolean ahoraEstaEntregada =
                "ENTREGADA".equalsIgnoreCase(
                        evento.getEstado()
                );

        if (yaEstabaEntregada || !ahoraEstaEntregada) {
            return;
        }

        misionesService
                .obtenerMisionActiva(
                        evento.getDonanteId()
                )
                .filter(
                        progreso ->
                                progreso.getMision()
                                        instanceof MisionDonacionesExitosas
                )
                .ifPresent(
                        progreso ->
                                misionesService.evaluarMisiones(
                                        donacionEntregada(evento),
                                        evento.getDestinatario(),
                                        evento.getHandleBluesky()
                                )
                );
    }

    @Transactional
    public void registrarDonacion(DonacionRegistradaEventoDTO evento) {

        validarEventoRegistrada(evento);

        obtenerOCrearDonante(
                evento.getDonanteId()
        );

        misionesService.evaluarMisiones(
                donacionRegistrada(evento),
                evento.getDestinatario(),
                evento.getHandleBluesky()
        );

        System.out.println(
                "[INCENTIVOS] Donación registrada evaluada para misiones."
                        + " donacionId="
                        + evento.getDonacionId()
                        + ", donanteId="
                        + evento.getDonanteId()
        );
    }

    // ---------- Traducción de eventos (contrato) a DonacionEvaluable (dominio) ----------

    private DonacionEvaluable donacionRegistrada(DonacionRegistradaEventoDTO evento) {
        List<ItemEvaluable> items = evento.getItems() == null
                ? List.of()
                : evento.getItems().stream()
                        .map(item -> new ItemEvaluable(
                                item.getCategoriaNombre(),
                                item.getCantidad() != null ? item.getCantidad() : 0
                        ))
                        .toList();

        return new DonacionEvaluable(
                evento.getDonanteId(),
                convertirFecha(evento.getFechaEpochMillis()),
                items,
                false
        );
    }

    private DonacionEvaluable donacionEntregada(DonacionAsignadaEventoDTO evento) {
        ItemEvaluable item = new ItemEvaluable(
                evento.getCategoriaNombre(),
                evento.getCantidad() != null ? evento.getCantidad() : 0
        );

        return new DonacionEvaluable(
                evento.getDonanteId(),
                convertirFecha(evento.getFechaEpochMillis()),
                List.of(item),
                true
        );
    }

    private void obtenerOCrearDonante(
            UUID donanteId
    ) {

        if (donanteRepository.existePorId(donanteId)) {
            return;
        }

        Donante donante =
                new Donante(donanteId);

        donanteRepository.guardar(donante);
    }

    private void crearActividad(
            DonacionAsignadaEventoDTO evento
    ) {

        ActividadDonacion actividad =
                new ActividadDonacion(
                        evento.getDonacionId(),
                        evento.getDonanteId(),
                        convertirFecha(
                                evento.getFechaEpochMillis()
                        ),
                        evento.getCantidad() != null
                                ? evento.getCantidad()
                                : 0,
                        evento.getCategoriaNombre(),
                        evento.getEstado() != null
                                ? evento.getEstado()
                                : "DESCONOCIDO",
                        evento.getEntidadId()
                );

        actividadDonacionRepository.guardar(actividad);
    }

    private void actualizarActividad(ActividadDonacion actividad, DonacionAsignadaEventoDTO evento) {

        if (evento.getEstado() != null) {
            actividad.actualizarEstado(evento.getEstado()
            );
        }

        if (evento.getEntidadId() != null) {
            actividad.asignarEntidad(
                    evento.getEntidadId()
            );
        }

        actividadDonacionRepository.guardar(
                actividad
        );
    }

    private LocalDate convertirFecha(
            Long fechaEpochMillis
    ) {

        if (fechaEpochMillis == null) {
            return LocalDate.now();
        }

        return Instant
                .ofEpochMilli(fechaEpochMillis)
                .atZone(
                        ZoneId.systemDefault()
                )
                .toLocalDate();
    }

    private void validarEvento(
            DonacionAsignadaEventoDTO evento
    ) {

        if (evento == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El evento de donación asignada no puede ser null"
            );
        }

        if (evento.getDonacionId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El evento debe tener donacionId"
            );
        }

        if (evento.getDonanteId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El evento debe tener donanteId"
            );
        }
    }

    private void validarEventoRegistrada(
            DonacionRegistradaEventoDTO evento
    ) {

        if (evento == null) {
            throw new IllegalArgumentException(
                    "El evento de donación registrada no puede ser null"
            );
        }

        if (evento.getDonanteId() == null) {
            throw new IllegalArgumentException(
                    "El evento de donación registrada debe tener donanteId"
            );
        }
    }
}
