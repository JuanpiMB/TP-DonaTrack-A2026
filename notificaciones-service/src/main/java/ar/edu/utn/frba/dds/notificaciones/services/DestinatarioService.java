package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.notificaciones.repositories.DestinatarioRepository;
import org.springframework.stereotype.Service;

@Service
public class DestinatarioService {
    private final DestinatarioRepository destinatariosRepository;

    public DestinatarioService(DestinatarioRepository destinatariosRepository) {
        this.destinatariosRepository = destinatariosRepository;
    }

}
