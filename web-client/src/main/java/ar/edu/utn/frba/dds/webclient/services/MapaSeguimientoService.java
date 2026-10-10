package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaActivaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.seguimiento.MapaSeguimientoVista;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class MapaSeguimientoService {

  private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

  public List<EntregaActivaDTO> ordenar(List<EntregaActivaDTO> entregas) {
    return entregas.stream()
        .sorted(this::porCamionYParada)
        .toList();
  }

  public Collection<List<EntregaActivaDTO>> porCamion(List<EntregaActivaDTO> entregas) {
    return entregas.stream()
        .collect(Collectors.groupingBy(
            entrega -> Objects.requireNonNullElse(idCamion(entrega), ""),
            LinkedHashMap::new, Collectors.toList()))
        .values();
  }

  public MapaSeguimientoVista mapa(List<EntregaActivaDTO> entregas) {
    MapaSeguimientoVista.Lugar deposito = entregas.stream()
        .map(EntregaActivaDTO::getOrigen)
        .filter(origen -> origen != null && origen.getLatitud() != null
            && origen.getLongitud() != null)
        .findFirst()
        .map(origen -> new MapaSeguimientoVista.Lugar(origen.getNombre(), null,
            origen.getLatitud(), origen.getLongitud()))
        .orElse(null);
    List<MapaSeguimientoVista.Lugar> destinos = List.copyOf(entregas.stream()
        .map(EntregaActivaDTO::getDestino)
        .filter(destino -> destino != null && destino.getLatitud() != null
            && destino.getLongitud() != null)
        .collect(Collectors.toMap(
            destino -> String.valueOf(destino.getIdEntidad()),
            destino -> new MapaSeguimientoVista.Lugar(destino.getRazonSocial(),
                destino.getDireccion(), destino.getLatitud(), destino.getLongitud()),
            (primero, repetido) -> primero,
            LinkedHashMap::new))
        .values());
    List<MapaSeguimientoVista.Camion> camiones = porCamion(entregas).stream()
        .map(this::camion)
        .flatMap(Optional::stream)
        .toList();

    List<String> ids = entregas.stream()
        .map(entrega -> String.valueOf(entrega.getIdEntrega()))
        .sorted()
        .toList();
    return new MapaSeguimientoVista(ids, LocalTime.now().format(HORA), destinos, deposito,
        camiones);
  }

  public Optional<EntregaActivaDTO> masReciente(List<EntregaActivaDTO> entregas) {
    return entregas.stream()
        .filter(entrega -> entrega.getPosicion() != null
            && entrega.getPosicion().getLatitud() != null
            && entrega.getPosicion().getLongitud() != null)
        .max(Comparator.comparing(entrega -> entrega.getPosicion().getHora(),
            Comparator.nullsFirst(Comparator.naturalOrder())));
  }

  public List<EntregaActivaDTO.Bien> bienes(EntregaActivaDTO entrega) {
    return entrega.getBienes() != null ? entrega.getBienes() : List.of();
  }

  public String idCamion(EntregaActivaDTO entrega) {
    return entrega.getCamion() != null && entrega.getCamion().getIdCamion() != null
        ? entrega.getCamion().getIdCamion().toString()
        : null;
  }

  public String patente(EntregaActivaDTO entrega) {
    return entrega.getCamion() != null ? entrega.getCamion().getPatente() : null;
  }

  public String hora(LocalDateTime momento) {
    return momento != null ? momento.format(HORA) : null;
  }

  private Optional<MapaSeguimientoVista.Camion> camion(List<EntregaActivaDTO> delCamion) {
    List<String> bienes = delCamion.stream()
        .flatMap(entrega -> bienes(entrega).stream())
        .map(EntregaActivaDTO.Bien::getDescripcion)
        .filter(Objects::nonNull)
        .toList();
    return masReciente(delCamion).map(entrega -> {
      EntregaActivaDTO.Posicion posicion = entrega.getPosicion();
      return new MapaSeguimientoVista.Camion(idCamion(entrega), patente(entrega),
          posicion.getLatitud(), posicion.getLongitud(), hora(posicion.getHora()), bienes);
    });
  }

  private int porCamionYParada(EntregaActivaDTO una, EntregaActivaDTO otra) {
    int porPatente = compararConNulosAlFinal(patente(una), patente(otra));
    if (porPatente != 0) {
      return porPatente;
    }
    int porCamion = compararConNulosAlFinal(idCamion(una), idCamion(otra));
    if (porCamion != 0) {
      return porCamion;
    }
    return compararConNulosAlFinal(una.getOrden(), otra.getOrden());
  }

  private static <T extends Comparable<T>> int compararConNulosAlFinal(T uno, T otro) {
    if (uno == null && otro == null) {
      return 0;
    }
    if (uno == null) {
      return 1;
    }
    if (otro == null) {
      return -1;
    }
    return uno.compareTo(otro);
  }
}
