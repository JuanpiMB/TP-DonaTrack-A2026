package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.services.ServicioDonacionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServicioDonacionController{

	private final ServicioDonacionService servicioDonacionService;

	public ServicioDonacionController(ServicioDonacionService servicioDonacionService) {
		this.servicioDonacionService = servicioDonacionService;
	}

	@GetMapping("/mensaje")
	public String obtenerMensaje(){
		return servicioDonacionService.obtenerMensajeServicio();
	}

}