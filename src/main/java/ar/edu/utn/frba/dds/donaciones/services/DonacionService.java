package ar.edu.utn.frba.dds.donaciones.services;

import org.springframework.stereotype.Service;

@Service
public class DonacionService {
	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}
}
