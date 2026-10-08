package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaActivaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.MapaSeguimientoVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.SeguimientoVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.TarjetaSeguimientoVista;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SeguimientoEntidadService {

  private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

  private final LogisticaApiService logisticaApiService;

  public SeguimientoVista seguimiento() {
    List<EntregaActivaDTO> entregas = logisticaApiService.obtenerEntregasActivas().stream()
        .sorted(SeguimientoEntidadService::porCamionYParada)
        .toList();
    Collection<List<EntregaActivaDTO>> porCamion = entregas.stream()
        .collect(Collectors.groupingBy(
            entrega -> Objects.requireNonNullElse(idCamion(entrega), ""),
            LinkedHashMap::new, Collectors.toList()))
        .values();
    List<TarjetaSeguimientoVista> tarjetas = porCamion.stream()
        .map(SeguimientoEntidadService::tarjeta)
        .toList();
    return new SeguimientoVista(entregas.size(), tarjetas, mapa(entregas, porCamion));
  }

  private static int porCamionYParada(EntregaActivaDTO una, EntregaActivaDTO otra) {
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

  private static TarjetaSeguimientoVista tarjeta(List<EntregaActivaDTO> delCamion) {
    EntregaActivaDTO primera = delCamion.get(0);
    String actualizadaA = masReciente(delCamion)
        .map(entrega -> hora(entrega.getPosicion().getHora()))
        .orElse(null);
    List<TarjetaSeguimientoVista.Bien> bienes = delCamion.stream()
        .flatMap(entrega -> bienes(entrega).stream())
        .map(bien -> new TarjetaSeguimientoVista.Bien(bien.getDescripcion(), bien.getCantidad()))
        .toList();
    return new TarjetaSeguimientoVista(idCamion(primera), patente(primera), actualizadaA, bienes);
  }

  private MapaSeguimientoVista mapa(List<EntregaActivaDTO> entregas,
                                    Collection<List<EntregaActivaDTO>> porCamion) {
    MapaSeguimientoVista.Lugar deposito = entregas.stream()
        .map(EntregaActivaDTO::getOrigen)
        .filter(origen -> origen != null && origen.getLatitud() != null
            && origen.getLongitud() != null)
        .findFirst()
        .map(origen -> new MapaSeguimientoVista.Lugar(origen.getNombre(), null,
            origen.getLatitud(), origen.getLongitud()))
        .orElse(null);
    MapaSeguimientoVista.Lugar entidad = entregas.stream()
        .map(EntregaActivaDTO::getDestino)
        .filter(destino -> destino != null && destino.getLatitud() != null
            && destino.getLongitud() != null)
        .findFirst()
        .map(destino -> new MapaSeguimientoVista.Lugar(destino.getRazonSocial(),
            destino.getDireccion(), destino.getLatitud(), destino.getLongitud()))
        .orElse(null);
    List<MapaSeguimientoVista.Camion> camiones = porCamion.stream()
        .map(SeguimientoEntidadService::camion)
        .flatMap(Optional::stream)
        .toList();

    List<String> ids = entregas.stream()
        .map(entrega -> String.valueOf(entrega.getIdEntrega()))
        .sorted()
        .toList();
    return new MapaSeguimientoVista(ids, LocalTime.now().format(HORA), entidad, deposito,
        camiones);
  }

  private static Optional<MapaSeguimientoVista.Camion> camion(List<EntregaActivaDTO> delCamion) {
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

  private static Optional<EntregaActivaDTO> masReciente(List<EntregaActivaDTO> entregas) {
    return entregas.stream()
        .filter(entrega -> entrega.getPosicion() != null
            && entrega.getPosicion().getLatitud() != null
            && entrega.getPosicion().getLongitud() != null)
        .max(Comparator.comparing(entrega -> entrega.getPosicion().getHora(),
            Comparator.nullsFirst(Comparator.naturalOrder())));
  }

  private static List<EntregaActivaDTO.Bien> bienes(EntregaActivaDTO entrega) {
    return entrega.getBienes() != null ? entrega.getBienes() : List.of();
  }

  private static String idCamion(EntregaActivaDTO entrega) {
    return entrega.getCamion() != null && entrega.getCamion().getIdCamion() != null
        ? entrega.getCamion().getIdCamion().toString()
        : null;
  }

  private static String patente(EntregaActivaDTO entrega) {
    return entrega.getCamion() != null ? entrega.getCamion().getPatente() : null;
  }

  private static String hora(LocalDateTime momento) {
    return momento != null ? momento.format(HORA) : null;
  }
}
