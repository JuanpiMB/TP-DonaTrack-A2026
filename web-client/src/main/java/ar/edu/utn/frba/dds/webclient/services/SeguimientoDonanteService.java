package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaActivaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.SeguimientoDonanteVista;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.TarjetaSeguimientoDonanteVista;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SeguimientoDonanteService {

  private final LogisticaApiService logisticaApiService;
  private final MapaSeguimientoService mapaSeguimientoService;

  public SeguimientoDonanteVista seguimiento() {
    List<EntregaActivaDTO> entregas =
        mapaSeguimientoService.ordenar(logisticaApiService.obtenerEntregasActivas());
    List<TarjetaSeguimientoDonanteVista> tarjetas = entregas.stream()
        .flatMap(entrega -> mapaSeguimientoService.bienes(entrega).stream()
            .map(bien -> tarjeta(entrega, bien)))
        .toList();
    return new SeguimientoDonanteVista(entregas.size(), tarjetas,
        mapaSeguimientoService.mapa(entregas));
  }

  private TarjetaSeguimientoDonanteVista tarjeta(EntregaActivaDTO entrega,
                                                 EntregaActivaDTO.Bien bien) {
    String actualizadaA = mapaSeguimientoService.masReciente(List.of(entrega))
        .map(conPosicion -> mapaSeguimientoService.hora(conPosicion.getPosicion().getHora()))
        .orElse(null);
    String entidad = entrega.getDestino() != null ? entrega.getDestino().getRazonSocial() : null;
    return new TarjetaSeguimientoDonanteVista(mapaSeguimientoService.idCamion(entrega),
        mapaSeguimientoService.patente(entrega), bien.getDescripcion(), entidad, actualizadaA);
  }
}
