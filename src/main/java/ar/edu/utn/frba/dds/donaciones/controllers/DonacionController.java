package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

	@PostMapping("/")
	public ResponseEntity<Donacion> crearDonacion(){
		return ResponseEntity.status(201).body(DonacionService.crearDonacion());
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

}