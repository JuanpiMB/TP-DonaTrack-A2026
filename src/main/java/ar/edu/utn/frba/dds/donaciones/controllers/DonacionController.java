package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

	private final DonacionService donacionService;

	public DonacionController(DonacionService donacionService) {
		this.donacionService = donacionService;
	}

	@GetMapping("/")
	public ResponseEntity<List<Donacion>> obtenerDonaciones() {
		return ResponseEntity.ok(donacionService.obtenerDonaciones());
	}

	@PostMapping
	public ResponseEntity<?> crearDonacion(@Valid @RequestBody DonacionRequest request) {
		Donacion donacionCreada = donacionService.crearDonacion(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
						"status", "success",
						"data", donacionCreada
				));
	}

	@PatchMapping("/")
	public ResponseEntity<Donacion> modificarDonacion(){
		return ResponseEntity.status(204).build(DonacionService.modificarDonacion());
	}

	@DeleteMapping("/")
	public ResponseEntity<Donacion> eliminarDonacion(){
		return ResponseEntity.status(204).build(DonacionService.eliminarDonacion());
	}



	@GetMapping("/mensaje")
	public String obtenerMensaje(){
		return donacionService.obtenerMensajeServicio();
	}


	public void validarDonacionBody(DonacionRequest donacionBody){

	}
}