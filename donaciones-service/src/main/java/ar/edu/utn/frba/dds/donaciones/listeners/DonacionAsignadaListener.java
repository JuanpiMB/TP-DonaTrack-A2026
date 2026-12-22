package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.donaciones.events.DonacionAsignadaEvent;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignadaParaIncentivos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class DonacionAsignadaListener {

    private final PublicadorDonacionAsignadaParaIncentivos publicadorDonacionAsignadaParaIncentivos;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notificarAIncentivos(DonacionAsignadaEvent evento) {
        publicadorDonacionAsignadaParaIncentivos.publicar(evento.datosParaIncentivos());
    }
}
