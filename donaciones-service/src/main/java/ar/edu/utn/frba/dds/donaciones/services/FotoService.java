package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.services.ports.AlmacenFotos;
import ar.edu.utn.frba.dds.donaciones.services.ports.FotoNoGuardadaException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FotoService {

  private final AlmacenFotos almacenFotos;
  private final Set<String> tiposPermitidos;
  private final DataSize tamanioMaximo;

  public FotoService(
      AlmacenFotos almacenFotos,
      @Value("${donaciones.fotos.tipos-permitidos}") List<String> tiposPermitidos,
      @Value("${donaciones.fotos.tamanio-maximo}") DataSize tamanioMaximo) {
    this.almacenFotos = almacenFotos;
    this.tiposPermitidos = tiposPermitidos.stream()
        .map(tipo -> tipo.trim().toLowerCase(Locale.ROOT))
        .collect(Collectors.toSet());
    this.tamanioMaximo = tamanioMaximo;
  }

  // Valida todas antes de subir la primera, para no dejar fotos sueltas si una es inválida
  public Map<Integer, String> guardarFotosDeBienes(Map<Integer, FotoSubida> fotosPorBien,
                                                   int cantidadBienes) {
    fotosPorBien.keySet().forEach(indice -> {
      if (indice < 0 || indice >= cantidadBienes) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "La foto foto_" + indice + " no corresponde a ningún bien de la donación");
      }
    });
    fotosPorBien.forEach(this::validar);

    Map<Integer, String> urls = new LinkedHashMap<>();
    fotosPorBien.forEach((indice, foto) -> urls.put(indice, guardar(foto)));
    return urls;
  }

  private void validar(Integer indice, FotoSubida foto) {
    String campo = "items[" + indice + "].foto";
    if (foto.contenido() == null || foto.contenido().length == 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, campo + ": la foto está vacía");
    }
    if (foto.contenido().length > tamanioMaximo.toBytes()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          campo + ": la foto supera los " + tamanioMaximo.toMegabytes() + " MB");
    }
    String tipo = foto.tipoContenido() == null ? "" : foto.tipoContenido().toLowerCase(Locale.ROOT);
    if (!tiposPermitidos.contains(tipo)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          campo + ": tiene que ser una imagen JPG, PNG o WEBP");
    }
  }

  private String guardar(FotoSubida foto) {
    try {
      return almacenFotos.guardar(foto.contenido());
    } catch (FotoNoGuardadaException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
          "No se pudo guardar la foto " + foto.nombreArchivo(), e);
    }
  }
}
