package ar.edu.utn.frba.dds.donaciones.services.ports;

public interface AlmacenFotos {

  // Devuelve la URL pública de la foto guardada
  String guardar(byte[] contenido);
}
