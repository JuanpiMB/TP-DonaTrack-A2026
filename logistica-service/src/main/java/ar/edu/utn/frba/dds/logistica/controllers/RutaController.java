package ar.edu.utn.frba.dds.logistica.controllers;

import ar.edu.utn.frba.dds.logistica.domain.ruta.Ruta;
import ar.edu.utn.frba.dds.logistica.requests.AsignarCamionRequest;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoRutaRequest;
import ar.edu.utn.frba.dds.logistica.requests.PosicionRequest;
import ar.edu.utn.frba.dds.logistica.requests.RutaRequest;
import ar.edu.utn.frba.dds.logistica.services.RutaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rutas")
@PreAuthorize("hasRole('ADMIN')")
public class RutaController {

	private final RutaService rutaService;

	public RutaController(RutaService rutaService) {
		this.rutaService = rutaService;
	}

	@GetMapping
	public ResponseEntity<?> obtenerRutas() {
		List<Ruta> rutas = rutaService.obtenerRutas();

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", rutas
		));
	}

	@GetMapping("/mias")
	@PreAuthorize("hasRole('CHOFER')")
	public ResponseEntity<?> obtenerMisRutas(Authentication autenticacion) {
		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", rutaService.rutasDelCamion(camionDelChofer(autenticacion))
		));
	}

	@GetMapping("/{idRuta}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> obtenerRuta(@PathVariable UUID idRuta) {
		Ruta ruta = rutaService.obtenerRuta(idRuta);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", ruta
		));
	}

	@PostMapping
	public ResponseEntity<?> crearRuta(@Valid @RequestBody RutaRequest request) {
		Ruta rutaCreada = rutaService.crearRuta(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
				"status", "success",
				"data", rutaCreada
		));
	}

	@PostMapping("/{idRuta}/iniciar")
	@PreAuthorize("hasAnyRole('ADMIN', 'CHOFER')")
	public ResponseEntity<?> iniciarRuta(@PathVariable UUID idRuta, Authentication autenticacion) {
		Ruta rutaIniciada = esChofer(autenticacion)
				? rutaService.iniciarRutaDelCamion(idRuta, camionDelChofer(autenticacion))
				: rutaService.iniciarRuta(idRuta);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"message", "Ruta iniciada. Se publicaron los eventos de notificación correspondientes.",
				"data", rutaIniciada
		));
	}

	@PutMapping("/{idRuta}")
	public ResponseEntity<?> modificarRuta(
			@PathVariable UUID idRuta,
			@Valid @RequestBody RutaRequest request
	) {
		Ruta rutaModificada = rutaService.modificarRuta(idRuta, request);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", rutaModificada
		));
	}

	@DeleteMapping("/{idRuta}")
	public ResponseEntity<?> eliminarRuta(@PathVariable UUID idRuta) {
		Ruta rutaEliminada = rutaService.eliminarRuta(idRuta);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", rutaEliminada
		));
	}

	@PatchMapping("/{idRuta}")
	public ResponseEntity<?> cambiarEstado(
			@PathVariable UUID idRuta,
			@Valid @RequestBody CambioEstadoRutaRequest request
	) {
		Ruta ruta = rutaService.cambiarEstado(idRuta, request);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", ruta
		));
	}

	@PostMapping("/{idRuta}/posicion")
	@PreAuthorize("hasAnyRole('ADMIN', 'CHOFER')")
	public ResponseEntity<?> actualizarPosicion(
			@PathVariable UUID idRuta,
			@Valid @RequestBody PosicionRequest request,
			Authentication autenticacion
	) {
		Ruta ruta = esChofer(autenticacion)
				? rutaService.actualizarPosicionDelCamion(idRuta, camionDelChofer(autenticacion), request)
				: rutaService.actualizarPosicion(idRuta, request);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", ruta
		));
	}

	@PostMapping("/{idRuta}/asignar-camion")
	public ResponseEntity<?> asignarCamion(
			@PathVariable UUID idRuta,
			@Valid @RequestBody AsignarCamionRequest request
			){
		Ruta rutaActualizada = rutaService.asignarCamion(idRuta, request.idCamion());

		return ResponseEntity.ok(Map.of(
				"status", "succes",
				"message", "camion asignado correctamente.",
				"data", rutaActualizada
		));
	}

	private boolean esChofer(Authentication autenticacion) {
		return autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> "ROLE_CHOFER".equals(autoridad.getAuthority()));
	}

	private UUID camionDelChofer(Authentication autenticacion) {
		return autenticacion.getDetails() instanceof String idCamion ? UUID.fromString(idCamion) : null;
	}
}