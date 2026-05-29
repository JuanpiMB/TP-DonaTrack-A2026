package ar.edu.utn.frba.dds.notificaciones.registries;

import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class MedioNotificacionRegistry {
    private final Map<MedioNotificacion, MedioDeNotificacion> mediosDisponibles;

    public MedioNotificacionRegistry(List<MedioDeNotificacion> mediosDisponibles) {
        this.mediosDisponibles = mediosDisponibles.stream()
                .collect(Collectors.toMap(
                        MedioDeNotificacion::medio,
                        Function.identity()
                ));
    }

    public MedioDeNotificacion obtenerMedio(MedioNotificacion medio) {
        MedioDeNotificacion medioDeNotificacion = this.mediosDisponibles.get(medio);

        if (medioDeNotificacion == null) {
            throw new RuntimeException("No existe un medio de notificación registrado para: " + medio);
        }

        return medioDeNotificacion;
    }
}