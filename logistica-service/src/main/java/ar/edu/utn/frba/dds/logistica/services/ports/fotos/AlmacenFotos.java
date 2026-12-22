package ar.edu.utn.frba.dds.logistica.services.ports.fotos;

public interface AlmacenFotos {

  // Devuelve la URL pública de la foto guardada
  String guardar(byte[] contenido);
}
