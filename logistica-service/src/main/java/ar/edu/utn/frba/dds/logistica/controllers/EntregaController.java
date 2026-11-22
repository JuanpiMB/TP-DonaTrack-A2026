package ar.edu.utn.frba.dds.logistica.controllers;

import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.requests.EntregaNoSatisfactoriaRequest;
import ar.edu.utn.frba.dds.logistica.requests.EntregaRequest;
import ar.edu.utn.frba.dds.logistica.responses.EntregaActivaResponse;
import ar.edu.utn.frba.dds.logistica.responses.EntregaRecibidaResponse;
import ar.edu.utn.frba.dds.logistica.services.EntregaService;
import ar.edu.utn.frba.dds.logistica.services.FotoSubida;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/entregas")
@PreAuthorize("hasRole('ADMIN')")
public class EntregaController {

	private final EntregaService entregaService;

	public EntregaController(EntregaService entregaService) {
		this.entregaService = entregaService;
	}

	@GetMapping
	public ResponseEntity<?> obtenerEntregas() {
		List<Entrega> entregas = entregaService.obtenerEntregas();

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entregas
		));
	}

	@GetMapping("/recibidas")
	@PreAuthorize("permitAll()")
	public ResponseEntity<?> obtenerEntregasRecibidas() {
		List<EntregaRecibidaResponse> entregas = entregaService.obtenerEntregasRecibidas();

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entregas
		));
	}

	@GetMapping("/activas")
	@PreAuthorize("hasAnyRole('ENTIDAD', 'DONANTE')")
	public ResponseEntity<?> obtenerEntregasActivas(Authentication autenticacion) {
		List<EntregaActivaResponse> entregas = List.of();
		if (esEntidad(autenticacion) && autenticacion.getDetails() instanceof String idDominio) {
			entregas = entregaService.obtenerEntregasActivas(UUID.fromString(idDominio));
		}
		if (esDonante(autenticacion) && autenticacion.getDetails() instanceof String idDominio) {
			entregas = entregaService.obtenerEntregasActivasDeDonante(UUID.fromString(idDominio));
		}

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entregas
		));
	}

	@GetMapping("/{idEntrega}")
	@PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'ENTIDAD')")
	public ResponseEntity<?> obtenerEntrega(@PathVariable UUID idEntrega) {
		Entrega entrega = entregaService.obtenerEntrega(idEntrega);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entrega
		));
	}

	@PostMapping
	public ResponseEntity<?> crearEntrega(@Valid @RequestBody EntregaRequest request) {
		Entrega entregaCreada = entregaService.crearEntrega(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
				"status", "success",
				"data", entregaCreada
		));
	}

	@PostMapping(path = "/{idEntrega}/confirmada", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasRole('ENTIDAD')")
	public ResponseEntity<?> confirmarRecepcion(
			@PathVariable UUID idEntrega,
			@RequestPart(name = "fotos", required = false) List<MultipartFile> fotos,
			Authentication autenticacion
	) {
		Entrega entregaConfirmada = entregaService.confirmarRecepcionDeLaEntidad(
				idEntrega, idDominioDelToken(autenticacion), fotosSubidas(fotos));

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"message", "Entrega confirmada. Se publicaron las notificaciones correspondientes.",
				"data", entregaConfirmada
		));
	}

	@PostMapping("/{idEntrega}/no-satisfactoria")
	@PreAuthorize("hasAnyRole('ENTIDAD', 'CHOFER')")
	public ResponseEntity<?> marcarNoSatisfactoria(
			@PathVariable UUID idEntrega,
			@Valid @RequestBody EntregaNoSatisfactoriaRequest request,
			Authentication autenticacion
	) {
		Entrega entregaNoSatisfactoria = esChofer(autenticacion)
				? entregaService.marcarNoSatisfactoriaDelCamion(
						idEntrega, idDominioDelToken(autenticacion), request.motivo())
				: entregaService.marcarNoSatisfactoriaDeLaEntidad(
						idEntrega, idDominioDelToken(autenticacion), request.motivo(), request.replanificable());

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"message", "Entrega marcada como no satisfactoria. Se publicaron las notificaciones correspondientes.",
				"data", entregaNoSatisfactoria
		));
	}

	@PutMapping("/{idEntrega}")
	public ResponseEntity<?> modificarEntrega(
			@PathVariable UUID idEntrega,
			@Valid @RequestBody EntregaRequest request
	) {
		Entrega entregaModificada = entregaService.modificarEntrega(idEntrega, request);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entregaModificada
		));
	}

	@DeleteMapping("/{idEntrega}")
	public ResponseEntity<?> eliminarEntrega(@PathVariable UUID idEntrega) {
		Entrega entregaEliminada = entregaService.eliminarEntrega(idEntrega);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entregaEliminada
		));
	}

	@PatchMapping("/{idEntrega}")
	public ResponseEntity<?> cambiarEstado(
			@PathVariable UUID idEntrega,
			@Valid @RequestBody CambioEstadoEntregaRequest cambioEstadoEntregaRequest
	) {
		Entrega entrega = entregaService.cambiarEstado(idEntrega, cambioEstadoEntregaRequest);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", entrega
		));
	}

	private boolean esEntidad(Authentication autenticacion) {
		return autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> "ROLE_ENTIDAD".equals(autoridad.getAuthority()));
	}

	private boolean esDonante(Authentication autenticacion) {
		return autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> "ROLE_DONANTE".equals(autoridad.getAuthority()));
	}

	private boolean esChofer(Authentication autenticacion) {
		return autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> "ROLE_CHOFER".equals(autoridad.getAuthority()));
	}

	private static List<FotoSubida> fotosSubidas(List<MultipartFile> archivos) {
		if (archivos == null) {
			return List.of();
		}
		return archivos.stream()
				.filter(archivo -> !archivo.isEmpty())
				.map(EntregaController::fotoSubida)
				.toList();
	}

	private static FotoSubida fotoSubida(MultipartFile archivo) {
		try {
			return new FotoSubida(archivo.getBytes(), archivo.getOriginalFilename(),
					archivo.getContentType());
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"No se pudo leer la foto " + archivo.getOriginalFilename(), e);
		}
	}

	private UUID idDominioDelToken(Authentication autenticacion) {
		return autenticacion.getDetails() instanceof String idDominio ? UUID.fromString(idDominio) : null;
	}
}