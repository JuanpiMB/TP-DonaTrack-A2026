package ar.edu.utn.frba.dds.notificaciones.registries;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MedioNotificacionRegistry {

    private final Map<TipoContacto, MedioDeNotificacion> mediosDisponibles;

    public MedioNotificacionRegistry(List<MedioDeNotificacion> mediosDisponibles) {
        this.mediosDisponibles = mediosDisponibles.stream()
                .collect(Collectors.toMap(
                        MedioDeNotificacion::medio,
                        Function.identity()
                ));
    }

    public MedioDeNotificacion obtenerMedio(TipoContacto tipoContacto) {

        MedioDeNotificacion medio = mediosDisponibles.get(tipoContacto);

        if (medio == null) {
            throw new RuntimeException("No existe un medio de notificación registrado para: " + tipoContacto);
        }

        return medio;
    }
}