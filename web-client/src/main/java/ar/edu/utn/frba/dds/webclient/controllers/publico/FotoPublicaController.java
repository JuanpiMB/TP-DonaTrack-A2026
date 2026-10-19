package ar.edu.utn.frba.dds.webclient.controllers.publico;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.EntregasPublicasApiService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Las fotos de recepción se guardan en Logística; el navegador las pide acá
@Controller
@RequiredArgsConstructor
public class FotoPublicaController {

  private static final Duration VIGENCIA_CACHE = Duration.ofDays(365);

  private final EntregasPublicasApiService entregasPublicasApiService;

  @GetMapping("/fotos/{idFoto}")
  public ResponseEntity<byte[]> foto(@PathVariable String idFoto) {
    try {
      return entregasPublicasApiService.buscarFoto(idFoto)
          .map(foto -> ResponseEntity.ok()
              .contentType(MediaType.parseMediaType(foto.tipoContenido()))
              .cacheControl(CacheControl.maxAge(VIGENCIA_CACHE).cachePublic())
              .body(foto.contenido()))
          .orElseGet(() -> ResponseEntity.notFound().build());
    } catch (ServicioException e) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
  }
}
