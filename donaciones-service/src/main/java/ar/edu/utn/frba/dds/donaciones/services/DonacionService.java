package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DonacionService {
	private final DonacionRepository donacionRepository;
	private final PropuestaRepository propuestaRepository;

	public DonacionService(DonacionRepository donacionRepository, PropuestaRepository propuestaRepository){
		this.donacionRepository = donacionRepository;
		this.propuestaRepository = propuestaRepository;
	}

	public List<Donacion> obtenerDonaciones() {
		return donacionRepository.obtenerDonaciones();
	}

	public Donacion crearDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donacion donacion = new Donacion(request.getDonacionId(), request.getDonanteId(), request.getItems());
		return donacionRepository.guardarDonacion(donacion);
	}

	public Donacion modificarDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donacion donacion = new Donacion(request.getDonacionId(), request.getDonanteId(), request.getItems());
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

	public List<DonacionAsignadaDTO> obtenerDonacionesAsignadas() {
		Map<Long, EntidadBeneficiaria> entidadPorDonacion = propuestaRepository.obtenerPropuestas().stream()
				.filter(propuesta -> propuesta.getEstado() == EstadoPropuesta.CONFIRMADA)
				.filter(propuesta -> propuesta.getEntidadFinal() != null)
				.collect(Collectors.toMap(
						propuesta -> propuesta.getDonacion().getIdDonacion(),
						propuesta -> propuesta.getEntidadFinal(),
						(unaEntidad, otraEntidad) -> unaEntidad));

		return donacionRepository.obtenerDonaciones().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(resultante -> resultante.getEstado() == EstadoDonacion.ASIGNACION_REALIZADA)
				.filter(resultante -> entidadPorDonacion.containsKey(resultante.getIdDonacion()))
				.map(resultante -> aDonacionAsignadaDTO(resultante, entidadPorDonacion.get(resultante.getIdDonacion())))
				.toList();
	}

	private DonacionAsignadaDTO aDonacionAsignadaDTO(DonacionResultante resultante, EntidadBeneficiaria entidad) {
		Bien bien = resultante.getBienADonar().getBien();
		Integer cantidad = resultante.getBienADonar().getCantidad();
		Double pesoTotal = bien.getPesoKg() != null ? bien.getPesoKg() * cantidad : null;
		Double volumenTotal = bien.getVolumenM3() != null ? bien.getVolumenM3() * cantidad : null;

		return new DonacionAsignadaDTO(
				resultante.getIdDonacion(), bien.getDescripcion(), cantidad, pesoTotal, volumenTotal,
				entidad.getIdEntidadBeneficiaria(), entidad.getDireccion(), entidad.getLatitud(), entidad.getLongitud());
	}

	public void aplicarCambioEstado(Long idDonacionResultante, String nuevoEstado, String motivo) {
		DonacionResultante resultante = donacionRepository.obtenerDonaciones().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getIdDonacion().equals(idDonacionResultante))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoAnterior = resultante.getEstado();
		EstadoDonacion estadoNuevo = EstadoDonacion.valueOf(nuevoEstado);

		resultante.setEstado(estadoNuevo);

		if (resultante.getHistorialEstados() == null) {
			resultante.setHistorialEstados(new ArrayList<>());
		}
		resultante.agregarEstadoAlHistorial(new HistorialEstados(
				estadoAnterior, estadoNuevo, new Date(), motivo));
	}

	public void marcarListaParaEntregar(Long idDonacion) {
		DonacionResultante resultante = donacionRepository.obtenerDonaciones().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getIdDonacion().equals(idDonacion))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoAnterior = resultante.getEstado();
		resultante.setEstado(EstadoDonacion.LISTA_PARA_EMTREGAR);
		resultante.agregarEstadoAlHistorial(new HistorialEstados(
				estadoAnterior, EstadoDonacion.LISTA_PARA_EMTREGAR, new Date(),
				"Ruta asignada por el planificador de rutas"));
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
