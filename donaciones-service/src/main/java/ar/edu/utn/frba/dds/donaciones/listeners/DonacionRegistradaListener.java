package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.SeparadorDonaciones;
import ar.edu.utn.frba.dds.donaciones.events.DonacionRegistradaEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionResultanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DonacionRegistradaListener {

    private final SeparadorDonaciones separadorDonaciones;
    private final DonacionResultanteRepository donacionResultanteRepository;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void procesarSeparacionDonacion(DonacionRegistradaEvent evento) {

        System.out.println("[EVENTO DOMINIO] Separando donación ID: " + evento.donacion().getIdDonacion());
        Donacion donacion = evento.donacion();

        List<DonacionResultante> resultantes = separadorDonaciones.separarDonacion(donacion);

        resultantes.forEach(donacionResultante -> donacionResultante.setDonacionAsociada(donacion));

        donacionResultanteRepository.saveAll(resultantes);

        if (donacion.getDonacionesResultantes() == null) {
            donacion.setDonacionesResultantes(resultantes);
        } else {
            donacion.getDonacionesResultantes().addAll(resultantes);
        }
    }
}