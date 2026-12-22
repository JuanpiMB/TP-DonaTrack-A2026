package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.events.DonanteImportadoEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class DonanteImportadoListener {

    private final PublicadorEventosDeNotificacion publicadorEventos;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notificarCredenciales(DonanteImportadoEvent evento) {
        Donante donante = evento.donante();
        DestinatarioNotificacionDTO destinatario = DonanteNotificacionMapper.destinatarioDe(donante);
        String email = destinatario.getEmail();
        if (email == null || email.endsWith("@demo.donatrack.local")) {
            return;
        }

        EventoNotificacionDTO notificacion = new EventoNotificacionDTO(
                "donante.credenciales",
                DonanteNotificacionMapper.destinatarioDe(donante)
        );
        notificacion.agregarDato("nombre", DonanteNotificacionMapper.nombreDe(donante));
        notificacion.agregarDato("password", evento.passwordTemporal());

        publicadorEventos.publicarEventoDeDonaciones("donante.credenciales", notificacion);
    }
}
