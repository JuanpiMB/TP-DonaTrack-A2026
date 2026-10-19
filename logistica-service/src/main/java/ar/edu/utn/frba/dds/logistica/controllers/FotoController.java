package ar.edu.utn.frba.dds.logistica.controllers;

import ar.edu.utn.frba.dds.logistica.services.FotoService;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fotos")
@PreAuthorize("permitAll()")
public class FotoController {

	private static final Duration VIGENCIA_CACHE = Duration.ofDays(365);

	private final FotoService fotoService;

	public FotoController(FotoService fotoService) {
		this.fotoService = fotoService;
	}

	@GetMapping("/{idFoto}")
	public ResponseEntity<byte[]> obtenerFoto(@PathVariable String idFoto) {
		return fotoService.buscar(idFoto)
				.map(foto -> ResponseEntity.ok()
						.contentType(MediaType.parseMediaType(foto.tipoContenido()))
						.cacheControl(CacheControl.maxAge(VIGENCIA_CACHE).cachePublic())
						.body(foto.contenido()))
				.orElseGet(() -> ResponseEntity.notFound().build());
	}
}
