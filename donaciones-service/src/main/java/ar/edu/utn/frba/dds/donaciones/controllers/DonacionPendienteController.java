package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonacionPendienteService;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/donaciones/pendientes")
@PreAuthorize("hasRole('ADMIN')")
public class DonacionPendienteController {

	private final DonacionPendienteService donacionPendienteService;
	private final DonacionService donacionService;

	public DonacionPendienteController(DonacionPendienteService donacionPendienteService, DonacionService donacionService) {
		this.donacionPendienteService = donacionPendienteService;
		this.donacionService = donacionService;
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
	public ResponseEntity<?> cargar(
			@Valid @RequestBody DonacionRequest request,
			Authentication autenticacion) {

		validarQueSeaSuya(request, autenticacion);
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
				"status", "success",
				"data", donacionPendienteService.cargar(request)
		));
	}

	// Misma carga, con fotos: la parte "donacion" es el JSON y cada "foto_N" es la foto del bien N
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
	public ResponseEntity<?> cargarConFotos(
			@Valid @RequestPart("donacion") DonacionRequest request,
			@RequestParam Map<String, MultipartFile> archivos,
			Authentication autenticacion) {

		validarQueSeaSuya(request, autenticacion);
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
				"status", "success",
				"data", donacionPendienteService.cargar(request, FotosDeBienes.desde(archivos))
		));
	}

	private void validarQueSeaSuya(DonacionRequest request, Authentication autenticacion) {
		boolean esAdmin = autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_ADMIN"));
		if (!esAdmin) {
			donacionService.validarQueDonacionSeaSuyo(request.getDonanteId(), autenticacion.getName());
		}
	}

	@GetMapping
	public ResponseEntity<?> obtenerTodas() {
		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", donacionPendienteService.obtenerTodas()
		));
	}

	@GetMapping("/mias")
	@PreAuthorize("hasRole('DONANTE')")
	public ResponseEntity<?> obtenerMias(Authentication autenticacion) {
		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", donacionPendienteService.obtenerDeDonante(autenticacion.getName())
		));
	}

	@PostMapping("/{id}/aceptar")
	public ResponseEntity<?> aceptar(@PathVariable UUID id) {
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
				"status", "success",
				"data", donacionPendienteService.aceptar(id)
		));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> rechazar(@PathVariable UUID id) {
		donacionPendienteService.rechazar(id);
		return ResponseEntity.ok(Map.of("status", "success"));
	}
}
