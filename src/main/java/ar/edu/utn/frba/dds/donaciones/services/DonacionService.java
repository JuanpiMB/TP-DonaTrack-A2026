package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DonacionService {
	private final DonacionRepository donacionRepository;
	private final NotificacionService notificacionService;

	public DonacionService(DonacionRepository donacionRepository, NotificacionService notificacionService){
		this.notificacionService = notificacionService;
		this.donacionRepository = donacionRepository;
	}

	public List<Donacion> obtenerDonaciones() {
		return donacionRepository.obtenerDonaciones();
	}

	public Donacion crearDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donacion donacion = new Donacion(request.getDonanteId(), request.getDonacionId(), request.getItems());
		List<HistorialEstados> historial = new ArrayList<>();
		donacion.setEstado(null);
		donacion.setHistorialEstados(historial);
		donacion.setDescripcionGeneral(null);

		return donacionRepository.guardarDonacion(donacion);
	}

	public Donacion modificarDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donacion donacion = new Donacion(request.getDonanteId(), request.getDonacionId(), request.getItems());
		return donacionRepository.modificarDonacion(donacion);
	}

	public Donacion eliminarDonacion(Long idDonacion){

		if(idDonacion == null || idDonacion <= 0)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a 0");

		return donacionRepository.eliminarDonacion(idDonacion);
	}

	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}

	public void validarDonacionBody(DonacionRequest donacion) {
		if (donacion.getDonanteId() == null || donacion.getDonanteId() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
		}

		if (donacion.getDonacionId() == null || donacion.getDonacionId() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a cero");
		}

		if(donacion.getItems().size() <= 0 || donacion.getItems() == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad de items a donar debe ser mayor a cero");
		}
	}
}
