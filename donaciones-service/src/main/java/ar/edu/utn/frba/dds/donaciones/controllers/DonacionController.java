package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.requests.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

	private final DonacionService donacionService;

	public DonacionController(DonacionService donacionService) {
		this.donacionService = donacionService;
	}

	@GetMapping
	public ResponseEntity<?> obtenerDonaciones() {
		List<Donacion> donaciones = donacionService.obtenerDonaciones();
		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", donaciones
		));
	}

	@PostMapping
	public ResponseEntity<?> crearDonacion(@Valid @RequestBody DonacionRequest request) {
		Donacion donacionCreada = donacionService.crearDonacion(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
						"status", "success",
						"data", donacionCreada
		));
	}

	/*@PatchMapping
	public ResponseEntity<?> modificarDonacion(@Valid @RequestBody DonacionRequest request){
		Donacion donacionModificada = donacionService.modificarDonacion(request);
		return ResponseEntity.status(HttpStatus.OK).body(Map.of(
				"status", "success",
				"data", donacionModificada
		));
	}*/

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminarDonacion(@PathVariable UUID id){
		Donacion donacionEliminada = donacionService.eliminarDonacion(id);

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", donacionEliminada
		));
	}


	@PatchMapping("/resultantes/{idResultante}/estado")
	public ResponseEntity<?> cambiarEstadoDonacionResultante(
			@PathVariable UUID idResultante,
			@Valid @RequestBody CambioEstadoDonacionRequest request) {

		DonacionResultante resultante = donacionService.aplicarCambioEstado(
				idResultante, null, request.estado(), request.motivo());

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", resultante
		));
	}

	/*@GetMapping("/asignadas")
	public ResponseEntity<?> obtenerDonacionesAsignadas() {
		List<DonacionAsignadaDTO> asignadas = donacionService.obtenerDonacionesAsignadas();
		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", asignadas
		));
	}*/

	/*@PatchMapping("/resultantes/{idResultante}/estado")
	public ResponseEntity<?> cambiarEstadoDonacionResultante(
			@PathVariable UUID idResultante,
			@Valid @RequestBody CambioEstadoRequest request) {

		DonacionResultante resultante = donacionService.aplicarCambioEstado(idResultante, null, request.nuevoEstado(), request.motivo());

		return ResponseEntity.ok(Map.of(
				"status", "success",
				"data", resultante
		));
	}*/


	@GetMapping("/mensaje")
	public String obtenerMensaje(){
		return donacionService.obtenerMensajeServicio();
	}


	public void validarDonacionBody(DonacionRequest donacionBody){

	}
}