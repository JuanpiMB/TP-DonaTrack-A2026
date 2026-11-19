package ar.edu.utn.frba.dds.webclient.services.chofer;

import ar.edu.utn.frba.dds.webclient.dto.logistica.RutaChoferDTO;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecorridoChoferService {

  private final LogisticaApiService logisticaApiService;

  public List<RutaChoferDTO> misRutas() {
    return logisticaApiService.obtenerMisRutas();
  }

  // Logística valida con el token que la ruta sea del camión del chofer
  public void iniciar(UUID idRuta) {
    logisticaApiService.iniciarRuta(idRuta);
  }
}
