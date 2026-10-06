package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.EntidadEnMapaDTO;
import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MapaEntregasService {

  private final EntregasPublicasApiService entregasPublicasApiService;

  public List<EntidadEnMapaDTO> entidadesConEntregas() {
    Map<UUID, List<EntregaRecibidaDTO>> porEntidad = entregasPublicasApiService
        .obtenerEntregasRecibidas()
        .stream()
        .filter(entrega -> entrega.getEntidad() != null
            && entrega.getEntidad().getIdEntidad() != null)
        .sorted(Comparator.comparing(EntregaRecibidaDTO::getFechaRecepcion,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .collect(Collectors.groupingBy(entrega -> entrega.getEntidad().getIdEntidad(),
            LinkedHashMap::new, Collectors.toList()));

    return porEntidad.values().stream()
        .map(entregas -> new EntidadEnMapaDTO(entregas.get(0).getEntidad(), entregas))
        .toList();
  }
}
