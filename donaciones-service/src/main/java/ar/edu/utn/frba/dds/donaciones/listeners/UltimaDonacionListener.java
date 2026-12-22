package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.events.DonacionRegistradaEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class UltimaDonacionListener {

    private final DonanteRepository donanteRepository;

    // BEFORE_COMMIT: la fecha se guarda en la misma transacción que la donación
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void actualizarUltimaDonacion(DonacionRegistradaEvent evento) {
        Donacion donacion = evento.donacion();
        Donante donante = donacion.getDonanteAsociado();

        donante.registrarDonacion(donacion.getFechaDonacion());
        donanteRepository.save(donante);
    }
}
