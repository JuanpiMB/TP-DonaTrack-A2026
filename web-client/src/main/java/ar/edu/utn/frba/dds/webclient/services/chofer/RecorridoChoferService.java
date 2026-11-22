package ar.edu.utn.frba.dds.webclient.services.chofer;

import ar.edu.utn.frba.dds.webclient.dto.logistica.PosicionChoferForm;
import ar.edu.utn.frba.dds.webclient.dto.logistica.RutaChoferDTO;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecorridoChoferService {

  private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

  private final LogisticaApiService logisticaApiService;

  public List<RutaChoferDTO> misRutas() {
    return logisticaApiService.obtenerMisRutas();
  }

  // Logística valida con el token que la ruta sea del camión del chofer
  public void iniciar(UUID idRuta) {
    logisticaApiService.iniciarRuta(idRuta);
  }

  // Logística ignora el replanificable cuando lo pide un chofer: siempre vuelve a planificarse
  public void marcarNoEntregada(UUID idEntrega, String motivo) {
    logisticaApiService.marcarNoSatisfactoria(idEntrega, motivo, true);
  }

  public void enviarPosicion(UUID idRuta, PosicionChoferForm posicion) {
    if (posicion.getLatitud() == null || posicion.getLongitud() == null) {
      throw new IllegalArgumentException("Faltan las coordenadas");
    }
    double velocidad = posicion.getVelocidadKmh() == null || posicion.getVelocidadKmh() < 0
        ? 0 : posicion.getVelocidadKmh();
    logisticaApiService.enviarPosicion(idRuta, posicion.getLatitud(), posicion.getLongitud(),
        velocidad, LocalDateTime.now(ZONA).withNano(0));
  }
}
