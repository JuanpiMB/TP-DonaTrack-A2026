package ar.edu.utn.frba.dds.logistica.services.ports.fotos;

import java.util.Optional;

public interface AlmacenFotos {
    String guardar(byte[] contenido, String nombreArchivo, String tipoContenido); // devuelve el id
    Optional<FotoAlmacenada> buscar(String idFoto);

}
