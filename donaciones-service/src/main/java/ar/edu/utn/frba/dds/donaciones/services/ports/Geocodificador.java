package ar.edu.utn.frba.dds.donaciones.services.ports;

import java.util.Optional;

public interface Geocodificador {

  Optional<Coordenadas> geocodificar(String direccion);

  record Coordenadas(Double latitud, Double longitud) {
  }
}
