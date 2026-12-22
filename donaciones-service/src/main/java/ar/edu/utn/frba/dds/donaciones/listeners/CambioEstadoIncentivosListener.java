package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.events.DonacionResultanteCambioEstadoEvent;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignadaParaIncentivos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.ZoneId;

/**
 * Mantiene al día la actividad de la donación en Incentivos. Usa la misma cola que la asignación:
 * Incentivos actualiza el estado de la actividad y, cuando llega ENTREGADA, evalúa la misión de
 * donaciones exitosas.
 */
@Component
@RequiredArgsConstructor
public class CambioEstadoIncentivosListener {

    private final PublicadorDonacionAsignadaParaIncentivos publicadorDonacionAsignadaParaIncentivos;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notificarAIncentivos(DonacionResultanteCambioEstadoEvent evento) {
        DonacionResultante resultante = evento.resultante();

        try {
            publicadorDonacionAsignadaParaIncentivos.publicar(armarEvento(resultante));
        } catch (Exception e) {
            // El cambio de estado ya está commiteado: no se revierte, solo se registra que Incentivos no se enteró.
            System.out.println("[RABBITMQ] No se pudo publicar el cambio de estado a Incentivos. idDonacionResultante="
                    + resultante.getId_donacion_resultante() + ", tipo=" + e.getClass().getSimpleName());
        }
    }

    private DonacionAsignadaEventoDTO armarEvento(DonacionResultante resultante) {
        Donacion donacion = resultante.getDonacionAsociada();
        Donante donante = donacion.getDonanteAsociado();

        long fechaEpochMillis = donacion.getFechaDonacion()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        return new DonacionAsignadaEventoDTO(
                resultante.getId_donacion_resultante(),
                donante.getId(),
                DonanteNotificacionMapper.destinatarioDe(donante),
                donante.getUsuarioBluesky(),
                resultante.getSubcategoria().getCategoria().getNombre(),
                resultante.getBienADonar().getCantidad(),
                resultante.getEstado().name(),
                fechaEpochMillis,
                null // la entidad no cambia: Incentivos conserva la que recibió al asignar
        );
    }
}
