package ar.edu.utn.frba.dds.incentivos.services;

import java.util.List;

public interface ProveedorActividadDonante {

  List<ActividadDonacion> obtenerActividad(Long donanteId);
}
