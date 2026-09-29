package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.events.DonanteRegistradoEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class DonanteRegistradoListener {

    private final PublicadorEventosDeNotificacion publicadorEventos;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notificarBienvenida(DonanteRegistradoEvent evento) {
        Donante donante = evento.donante();

        EventoNotificacionDTO notificacion = new EventoNotificacionDTO(
                "donante.bienvenida",
                DonanteNotificacionMapper.destinatarioDe(donante)
        );
        notificacion.agregarDato("nombre", DonanteNotificacionMapper.nombreDe(donante));

        publicadorEventos.publicarEventoDeDonaciones("donante.bienvenida", notificacion);
    }
}
