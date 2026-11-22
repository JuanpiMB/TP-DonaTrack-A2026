package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.ItemDonadoDTO;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.events.DonacionRegistradaEvent;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionRegistradaParaIncentivos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.ZoneId;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DonacionRegistradaIncentivosListener {

    private final PublicadorDonacionRegistradaParaIncentivos publicadorDonacionRegistradaParaIncentivos;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notificarAIncentivos(DonacionRegistradaEvent evento) {
        Donacion donacion = evento.donacion();

        try {
            publicadorDonacionRegistradaParaIncentivos.publicar(armarEvento(donacion));
        } catch (Exception e) {
            // La donación ya está commiteada: no se revierte, solo se registra que Incentivos no se enteró.
            System.out.println("[RABBITMQ] No se pudo publicar la donación registrada a Incentivos. idDonacion="
                    + donacion.getIdDonacion() + ", tipo=" + e.getClass().getSimpleName());
        }
    }

    private DonacionRegistradaEventoDTO armarEvento(Donacion donacion) {
        List<ItemDonadoDTO> items = donacion.getDonacionesResultantes().stream()
                .map(this::armarItem)
                .toList();

        long fechaEpochMillis = donacion.getFechaDonacion()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        Donante donante = donacion.getDonanteAsociado();

        return new DonacionRegistradaEventoDTO(
                donacion.getIdDonacion(),
                donante.getId(),
                DonanteNotificacionMapper.destinatarioDe(donante),
                donante.getUsuarioBluesky(),
                fechaEpochMillis,
                items
        );
    }

    private ItemDonadoDTO armarItem(DonacionResultante resultante) {
        return new ItemDonadoDTO(
                resultante.getBienADonar().getCantidad(),
                resultante.getSubcategoria().getCategoria().getNombre()
        );
    }
}
