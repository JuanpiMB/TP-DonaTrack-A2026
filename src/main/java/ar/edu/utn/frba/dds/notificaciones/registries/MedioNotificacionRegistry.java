package ar.edu.utn.frba.dds.notificaciones.registries;

import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MedioNotificacionRegistry {
    private final Map<String, MedioDeNotificacion> mediosDisponibles;

    public MedioNotificacionRegistry(Map<String, MedioDeNotificacion> mediosDisponibles) {
        this.mediosDisponibles = mediosDisponibles;
    }

    public MedioDeNotificacion obtenerMedio(String medio) {
        MedioDeNotificacion medioDeNotificacion = this.mediosDisponibles.get(medio.toUpperCase());

        if (medioDeNotificacion == null) {
            throw new RuntimeException("No existe un medio de notificación registrado para: " + medio);
        }

        return medioDeNotificacion;
    }
}