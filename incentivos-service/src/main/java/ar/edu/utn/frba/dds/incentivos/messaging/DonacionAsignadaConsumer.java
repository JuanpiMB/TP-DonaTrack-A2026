package ar.edu.utn.frba.dds.incentivos.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.actividad.ActividadDonacion;
import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionDonacionesExitosas;
import ar.edu.utn.frba.dds.incentivos.repositories.ActividadDonacionRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.services.MisionesService;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaConsumer {

    private final ActividadDonacionRepository actividadDonacionRepository;
    private final DonanteRepository donanteRepository;
    private final MisionesService misionesService;

    public DonacionAsignadaConsumer(
            ActividadDonacionRepository actividadDonacionRepository,
            DonanteRepository donanteRepository,
            MisionesService misionesService
    ) {
        this.actividadDonacionRepository = actividadDonacionRepository;
        this.donanteRepository = donanteRepository;
        this.misionesService = misionesService;
    }

    @Transactional
    @RabbitListener(
            queues = "${donatrack.rabbit.incentivos.queue}"
    )
    public void recibir(DonacionAsignadaEventoDTO evento) {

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

        crearActividad(evento);

        misionesService.evaluarMisiones(evento);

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
                                        evento
                                )
                );
    }

    private void obtenerOCrearDonante(
            java.util.UUID donanteId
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

        actividadDonacionRepository.guardar(
                actividad
        );
    }

    private void actualizarActividad(
            ActividadDonacion actividad,
            DonacionAsignadaEventoDTO evento
    ) {

        if (evento.getEstado() != null) {
            actividad.actualizarEstado(
                    evento.getEstado()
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
            throw new IllegalArgumentException(
                    "El evento de donación asignada no puede ser null"
            );
        }

        if (evento.getDonacionId() == null) {
            throw new IllegalArgumentException(
                    "El evento debe tener donacionId"
            );
        }

        if (evento.getDonanteId() == null) {
            throw new IllegalArgumentException(
                    "El evento debe tener donanteId"
            );
        }
    }
}