package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.services.FotoSubida;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// Lee las partes "foto_N" de un alta multipart: N es la posición del bien en la lista de items
final class FotosDeBienes {

	private static final String PREFIJO = "foto_";

	private FotosDeBienes() {
	}

	static Map<Integer, FotoSubida> desde(Map<String, MultipartFile> archivos) {
		Map<Integer, FotoSubida> fotos = new HashMap<>();
		archivos.forEach((parte, archivo) -> {
			if (!parte.startsWith(PREFIJO) || archivo.isEmpty()) {
				return;
			}
			try {
				fotos.put(Integer.parseInt(parte.substring(PREFIJO.length())),
						new FotoSubida(archivo.getBytes(), archivo.getOriginalFilename(),
								archivo.getContentType()));
			} catch (NumberFormatException e) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"La parte " + parte + " no indica a qué bien pertenece la foto");
			} catch (IOException e) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"No se pudo leer la foto " + archivo.getOriginalFilename(), e);
			}
		});
		return fotos;
	}
}
