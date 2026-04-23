package  ar.edu.utn.frba.dds.servicioDonaciones;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServicioDonacionController{
	// Aca se deberia recibir un service que delegue la solicitud y como rta envie lo que obtenga del service.
	@GetMapping("/mensaje")
	public String obtenerMensaje(){
		return "Hola desde el servicio de Donaciones";
	}

}