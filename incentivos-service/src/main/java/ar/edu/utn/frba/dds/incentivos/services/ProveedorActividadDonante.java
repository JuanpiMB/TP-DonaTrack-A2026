package ar.edu.utn.frba.dds.incentivos.services;

import java.util.List;
import java.util.UUID;

public interface ProveedorActividadDonante {

  List<ActividadDonacion> obtenerActividad(UUID donanteId);
}