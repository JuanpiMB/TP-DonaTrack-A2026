
package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.requests.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/donaciones")
@PreAuthorize("hasRole('ADMIN')")
public class DonacionController {

	private static final Logger log = LoggerFactory.getLogger(DonacionController.class);

	private final DonacionService donacionService;

	public DonacionController(DonacionService donacionService) {
		this.donacionService = donacionService;
	}

	// OBTENER TODAS LAS DONACIONES (ADMIN)

	@GetMapping
	public ResponseEntity<?> obtenerDonaciones() {

		List<Donacion> donaciones =
				donacionService.obtenerDonaciones();

		log.info("evento=donaciones_listadas resultado=ok cantidad={}", donaciones.size());
		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", donaciones
		));
	}

	// CREAR DONACIÓN (ADMIN)

	@PostMapping
	public ResponseEntity<?> crearDonacion(
			@Valid @RequestBody DonacionRequest request) {

		Donacion donacionCreada =
				donacionService.crearDonacion(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(
				Map.of(
						"status", "success",
						"data", donacionCreada
				)
		);
	}

	// Misma alta, con fotos: la parte "donacion" es el JSON y cada "foto_N" es la foto del bien N
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> crearDonacionConFotos(
			@Valid @RequestPart("donacion") DonacionRequest request,
			@RequestParam Map<String, MultipartFile> archivos) {

		Donacion donacionCreada =
				donacionService.crearDonacion(request, FotosDeBienes.desde(archivos));

		return ResponseEntity.status(HttpStatus.CREATED).body(
				Map.of(
						"status", "success",
						"data", donacionCreada
				)
		);
	}

	// ELIMINAR DONACIÓN (ADMIN)

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminarDonacion(
			@PathVariable UUID id) {

		Donacion donacionEliminada =
				donacionService.eliminarDonacion(id);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", donacionEliminada
		));
	}

	// CAMBIAR ESTADO DE DONACIÓN RESULTANTE (ADMIN)

	@PatchMapping("/resultantes/{idResultante}/estado")
	public ResponseEntity<?> cambiarEstadoDonacionResultante(
			@PathVariable UUID idResultante,
			@Valid @RequestBody CambioEstadoDonacionRequest request) {

		DonacionResultante resultante =
				donacionService.aplicarCambioEstado(
						idResultante,
						null,
						request.estado(),
						request.motivo()
				);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", resultante
		));
	}

	// OBTENER TODAS LAS DONACIONES ASIGNADAS (ADMIN)

	@GetMapping("/asignadas")
	public ResponseEntity<?> obtenerDonacionesAsignadas() {

		List<DonacionAsignadaDTO> asignadas =
				donacionService.obtenerDonacionesAsignadas();

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", asignadas
		));
	}

	// NUEVO: MIS DONACIONES ASIGNADAS (ENTIDAD BENEFICIARIA)

	@GetMapping("/mis-asignadas")
	@PreAuthorize("hasRole('ENTIDAD')")
	public ResponseEntity<?> obtenerMisDonacionesAsignadas(
			Authentication authentication) {

		// El filtro JWT guardó el idDominio en los
		// detalles de la autenticación.

		Object detalle = authentication != null
				? authentication.getDetails()
				: null;

		if (!(detalle instanceof String idDominio)
				|| idDominio.isBlank()) {

			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"No se pudo identificar la entidad autenticada"
			);
		}

		// Convertir el identificador validado a UUID.

		UUID idEntidad;

		try {

			idEntidad = UUID.fromString(idDominio);

		} catch (IllegalArgumentException e) {

			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"El identificador de la entidad no es válido"
			);
		}

		// Consultar solamente las asignaciones confirmadas
		// correspondientes a la entidad autenticada.

		List<DonacionAsignadaDTO> asignadas =
				donacionService.obtenerDonacionesAsignadasPorEntidad(
						idEntidad
				);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", asignadas
		));
	}

	// MENSAJE DEL SERVICIO (ADMIN)

	@GetMapping("/mensaje")
	public String obtenerMensaje() {

		return donacionService.obtenerMensajeServicio();
	}

	public void validarDonacionBody(DonacionRequest donacionBody) {

	}
}
