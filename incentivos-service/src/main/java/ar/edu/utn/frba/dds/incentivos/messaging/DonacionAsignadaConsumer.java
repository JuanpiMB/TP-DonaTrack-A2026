package ar.edu.utn.frba.dds.incentivos.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.actividad.ActividadDonacion;
import ar.edu.utn.frba.dds.incentivos.repositories.ActividadDonacionRepository;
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
    private final MisionesService misionesService;

    public DonacionAsignadaConsumer(
            ActividadDonacionRepository actividadDonacionRepository,
            MisionesService misionesService
    ) {
        this.actividadDonacionRepository = actividadDonacionRepository;
        this.misionesService = misionesService;
    }

    @Transactional
    @RabbitListener(queues = "${donatrack.rabbit.incentivos.queue}")
    public void recibir(DonacionAsignadaEventoDTO evento) {

        validarEvento(evento);

        Optional<ActividadDonacion> actividadExistente =
                actividadDonacionRepository.obtenerPorDonacionId(
                        evento.getDonacionId()
                );

        if (actividadExistente.isPresent()) {

            actualizarActividad(
                    actividadExistente.get(),
                    evento
            );

            System.out.println(
                    "[INCENTIVOS] Evento de donación ya procesado."
                            + " Se actualizó la actividad sin volver"
                            + " a incrementar el progreso."
                            + " donacionId="
                            + evento.getDonacionId()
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

    private void crearActividad(
            DonacionAsignadaEventoDTO evento
    ) {

        ActividadDonacion actividad =
                new ActividadDonacion(
                        evento.getDonacionId(),
                        evento.getDonanteId(),
                        convertirFecha(evento.getFechaEpochMillis()),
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

        actividadDonacionRepository.guardar(actividad);
    }

    private LocalDate convertirFecha(
            Long fechaEpochMillis
    ) {

        if (fechaEpochMillis == null) {
            return LocalDate.now();
        }

        return Instant
                .ofEpochMilli(fechaEpochMillis)
                .atZone(ZoneId.systemDefault())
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