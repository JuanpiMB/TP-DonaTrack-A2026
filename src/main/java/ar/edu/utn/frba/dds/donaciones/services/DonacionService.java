package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
public class DonacionService {
	private final DonacionRepository donacionRepository;

	public DonacionService(DonacionRepository donacionRepository){
		this.donacionRepository = donacionRepository;
	}

	public List<Donacion> obtenerDonaciones() {
		return donacionRepository.obtenerDonaciones();
	}

	public Donacion crearDonacion(@RequestBody DonacionRequest request){
		return donacionRepository.crearDonacion(request);
	}

	public Donacion modificarDonacion(){
		return donacionRepository.modificarDonacion();
	}

	public Donacion eliminarDonacion(){
		return donacionRepository.eliminarDonacion();
	}

	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}
}
