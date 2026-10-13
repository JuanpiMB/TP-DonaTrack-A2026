package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaActivaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.EntregaConfirmableVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.SeguimientoVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.TarjetaSeguimientoVista;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SeguimientoEntidadService {

  private final LogisticaApiService logisticaApiService;
  private final MapaSeguimientoService mapaSeguimientoService;

  public SeguimientoVista seguimiento() {
    List<EntregaActivaDTO> entregas =
        mapaSeguimientoService.ordenar(logisticaApiService.obtenerEntregasActivas());
    List<TarjetaSeguimientoVista> tarjetas = mapaSeguimientoService.porCamion(entregas).stream()
        .map(this::tarjeta)
        .toList();
    return new SeguimientoVista(entregas.size(), tarjetas,
        mapaSeguimientoService.mapa(entregas),
        entregas.stream().map(SeguimientoEntidadService::confirmable).toList());
  }


  private static EntregaConfirmableVista confirmable(EntregaActivaDTO entrega) {
    String bienes = entrega.getBienes() == null || entrega.getBienes().isEmpty()
        ? "Sin detalle de bienes"
        : entrega.getBienes().stream()
            .map(bien -> bien.getCantidad() + " " + bien.getDescripcion())
            .collect(Collectors.joining(" · "));

    return new EntregaConfirmableVista(
        entrega.getIdEntrega(),
        entrega.getCamion() != null ? entrega.getCamion().getPatente() : null,
        bienes,
        entrega.getDestino() != null ? entrega.getDestino().getDireccion() : null);
  }

  private TarjetaSeguimientoVista tarjeta(List<EntregaActivaDTO> delCamion) {
    EntregaActivaDTO primera = delCamion.get(0);
    String actualizadaA = mapaSeguimientoService.masReciente(delCamion)
        .map(entrega -> mapaSeguimientoService.hora(entrega.getPosicion().getHora()))
        .orElse(null);
    List<TarjetaSeguimientoVista.Bien> bienes = delCamion.stream()
        .flatMap(entrega -> mapaSeguimientoService.bienes(entrega).stream())
        .map(bien -> new TarjetaSeguimientoVista.Bien(bien.getDescripcion(), bien.getCantidad()))
        .toList();
    return new TarjetaSeguimientoVista(mapaSeguimientoService.idCamion(primera),
        mapaSeguimientoService.patente(primera), actualizadaA, bienes);
  }
}
