package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DonacionService {
	private final DonacionRepository donacionRepository;
	private final DonanteRepository donanteRepository;
	private final PropuestaRepository propuestaRepository;

	public DonacionService(DonacionRepository donacionRepository, DonanteRepository donanteRepository, PropuestaRepository propuestaRepository){
		this.donacionRepository = donacionRepository;
        this.donanteRepository = donanteRepository;
        this.propuestaRepository = propuestaRepository;
	}

	public List<Donacion> obtenerDonaciones() {
		return donacionRepository.findAll();
	}

	public Donacion crearDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donante donante = this.donanteRepository.findById(request.getDonanteId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "El donante no fue encontrado"));
		Donacion donacion = new Donacion(donante, request.getItems());
		return donacionRepository.save(donacion);
	}

	/*public Donacion modificarDonacion(DonacionRequest request){
		this.validarDonacionBody(request);
		Donante donante = this.donanteRepository.getById(request.getDonanteId());
		Donacion donacion = new Donacion(donante, request.getItems());
		return donacionRepository.modificarDonacion(donacion);
	}*/

	public Donacion eliminarDonacion(UUID idDonacion){
		if(idDonacion == null)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la donacion debe ser mayor a 0");

		Donacion donacion = donacionRepository.findById(idDonacion)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación no fue encontrada"));

		donacionRepository.delete(donacion);
		return donacion;
	}

	public String obtenerMensajeServicio(){
		return "Hola desde el Servicio de Donaciones";
	}

	public List<DonacionAsignadaDTO> obtenerDonacionesAsignadas() {
		Map<UUID, EntidadBeneficiaria> entidadPorDonacion = propuestaRepository.obtenerPropuestas().stream()
				.filter(propuesta -> propuesta.getEstado() == EstadoPropuesta.CONFIRMADA)
				.filter(propuesta -> propuesta.getEntidadFinal() != null)
				.collect(Collectors.toMap(
						propuesta -> propuesta.getDonacion().getId_donacion_resultante(),
						propuesta -> propuesta.getEntidadFinal(),
						(unaEntidad, otraEntidad) -> unaEntidad));

		return donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(resultante -> resultante.getEstado() == EstadoDonacion.ASIGNACION_REALIZADA)
				.filter(resultante -> entidadPorDonacion.containsKey(resultante.getId_donacion_resultante()))
				.map(resultante -> aDonacionAsignadaDTO(resultante, entidadPorDonacion.get(resultante.getId_donacion_resultante())))
				.toList();
	}

	private DonacionAsignadaDTO aDonacionAsignadaDTO(DonacionResultante resultante, EntidadBeneficiaria entidad) {
		Bien bien = resultante.getBienADonar().getBien();
		Integer cantidad = resultante.getBienADonar().getCantidad();
		Double pesoTotal = bien.getPesoKg() != null ? bien.getPesoKg() * cantidad : null;
		Double volumenTotal = bien.getVolumenM3() != null ? bien.getVolumenM3() * cantidad : null;

		return new DonacionAsignadaDTO(
				resultante.getId_donacion_resultante(), bien.getDescripcion(), cantidad, pesoTotal, volumenTotal,
				entidad.getId_entidad_beneficiaria(), entidad.getDireccion(), entidad.getLatitud(), entidad.getLongitud());
	}

	public void aplicarCambioEstado(UUID idDonacionResultante,UUID idUsuario, String nuevoEstado, String motivo) {
		DonacionResultante resultante = donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getId_donacion_resultante().equals(idDonacionResultante))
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
				estadoAnterior, estadoNuevo, new Date(), idUsuario, motivo));
	}

	public void marcarListaParaEntregar(UUID idDonacion, UUID usuario) {
		DonacionResultante resultante = donacionRepository.findAll().stream()
				.flatMap(donacion -> donacion.getDonacionesResultantes().stream())
				.filter(candidata -> candidata.getId_donacion_resultante().equals(idDonacion))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La donación resultante no fue encontrada"));

		EstadoDonacion estadoAnterior = resultante.getEstado();
		resultante.setEstado(EstadoDonacion.LISTA_PARA_EMTREGAR);
		resultante.agregarEstadoAlHistorial(new HistorialEstados(
				estadoAnterior, EstadoDonacion.LISTA_PARA_EMTREGAR, new Date(),usuario,
				"Ruta asignada por el planificador de rutas"));
	}

	public void validarDonacionBody(DonacionRequest donacion) {
		if (donacion.getDonanteId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
		}

		if(donacion.getItems().size() <= 0 || donacion.getItems() == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad de items a donar debe ser mayor a cero");
		}
	}
}
