package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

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
		this.validarDonacionBody(request);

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

	public void validarDonacionBody(DonacionRequest donacion) {
		if (donacion.getDonanteId() == null || donacion.getDonanteId() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id debe ser mayor a cero");
		}
		if(donacion.getItems().size() <= 0 || donacion.getItems() == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad de items a donar debe ser mayor a cero");
		}
	}
}
