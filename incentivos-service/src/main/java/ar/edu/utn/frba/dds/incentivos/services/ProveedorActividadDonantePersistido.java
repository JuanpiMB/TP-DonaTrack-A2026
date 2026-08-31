package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.repositories.ActividadDonacionRepository;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProveedorActividadDonantePersistido
        implements ProveedorActividadDonante {

    private final ActividadDonacionRepository actividadDonacionRepository;

    public ProveedorActividadDonantePersistido(
            ActividadDonacionRepository actividadDonacionRepository
    ) {
        this.actividadDonacionRepository = actividadDonacionRepository;
    }

    @Override
    public List<ActividadDonacion> obtenerActividad(UUID donanteId) {

        if (donanteId == null) {
            throw new IllegalArgumentException(
                    "El id del donante no puede ser null"
            );
        }

        return actividadDonacionRepository
                .obtenerPorDonanteId(donanteId)
                .stream()
                .map(actividadPersistida -> new ActividadDonacion(
                        actividadPersistida.getFecha(),
                        actividadPersistida.getTotalBienes(),
                        actividadPersistida.getEntidadId() != null
                                ? Set.of(actividadPersistida.getEntidadId())
                                : Set.of()
                ))
                .toList();
    }
}