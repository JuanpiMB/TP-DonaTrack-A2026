package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.entrega.HistorialEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.requests.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.dds.logistica.requests.EntregaRequest;
import ar.edu.utn.frba.dds.notificaciones.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.PublicadorEventosDeNotificacion;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EntregaService {

	private final EntregaRepository entregaRepository;
	private final CamionRepository camionRepository;
	private final EntidadBeneficiariaRepository entidadRepository;
	private final DonacionRepository donacionRepository;
	private final DonanteRepository donanteRepository;
	private final PublicadorEventosDeNotificacion publicadorEventos;
	private final String adminEmail;
	private final String adminNombre;

	public EntregaService(
			EntregaRepository entregaRepository,
			CamionRepository camionRepository,
			EntidadBeneficiariaRepository entidadRepository,
			DonacionRepository donacionRepository,
			DonanteRepository donanteRepository,
			PublicadorEventosDeNotificacion publicadorEventos,
			@Value("${donatrack.admin.email:fernandocab912@gmail.com}") String adminEmail,
			@Value("${donatrack.admin.nombre:Administración DonaTrack}") String adminNombre
	) {
		this.entregaRepository = entregaRepository;
		this.camionRepository = camionRepository;
		this.entidadRepository = entidadRepository;
		this.donacionRepository = donacionRepository;
		this.donanteRepository = donanteRepository;
		this.publicadorEventos = publicadorEventos;
		this.adminEmail = adminEmail;
		this.adminNombre = adminNombre;
	}

	public List<Entrega> obtenerEntregas() {
		return entregaRepository.obtenerEntregas();
	}

	public Entrega obtenerEntrega(Long idEntrega) {
		validarId(idEntrega);
		return entregaRepository.buscarEntregaPorId(idEntrega);
	}

	public Entrega crearEntrega(EntregaRequest request) {
		validarRequestCreacion(request);

		if (entregaRepository.existeEntregaConId(request.idEntrega())) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Ya existe una entrega con ese id"
			);
		}

		Entrega entrega = construirEntregaDesdeRequest(request, request.idEntrega());
		entrega.setHistorial(generarHistorialInicial(request.estadoEntrega()));

		return entregaRepository.guardarEntrega(entrega);
	}

	public Entrega modificarEntrega(Long idEntrega, EntregaRequest request) {
		validarId(idEntrega);
		validarRequestModificacion(request);

		Entrega entregaExistente = entregaRepository.buscarEntregaPorId(idEntrega);
		Entrega entregaModificada = construirEntregaDesdeRequest(request, idEntrega);

		if (entregaExistente.getHistorial() == null) {
			entregaModificada.setHistorial(new ArrayList<>());
		} else {
			entregaModificada.setHistorial(entregaExistente.getHistorial());
		}

		if (!entregaExistente.getEstadoEntrega().equals(request.estadoEntrega())) {
			entregaModificada.getHistorial().add(
					new HistorialEstadoEntrega(request.estadoEntrega(), LocalDateTime.now())
			);
		}

		return entregaRepository.modificarEntrega(entregaModificada);
	}

	public Entrega eliminarEntrega(Long idEntrega) {
		validarId(idEntrega);
		return entregaRepository.eliminarEntrega(idEntrega);
	}

	public Entrega cambiarEstado(Long idEntrega, CambioEstadoEntregaRequest request) {
		if (request.estadoEntrega() == EstadoEntrega.RECIBIDA) {
			if (request.fotos() == null || request.fotos().isEmpty()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"Debe adjuntar al menos una foto de la donación recibida"
				);
			}
			return confirmarRecepcion(idEntrega, request.fotos());
		}

		if (request.estadoEntrega() == EstadoEntrega.NO_RECIBIDA) {
			if (request.justificacion() == null || request.justificacion().isBlank()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"La justificación es obligatoria"
				);
			}
			return marcarNoRecibida(idEntrega, request.justificacion());
		}

		throw new ResponseStatusException(
				HttpStatus.BAD_REQUEST,
				"Transición de estado no soportada"
		);
	}

	private Entrega confirmarRecepcion(Long idEntrega, List<String> fotos) {
		validarId(idEntrega);
		Entrega entrega = entregaRepository.buscarEntregaPorId(idEntrega);
		entrega.confirmarRecepcion(fotos);
		return entrega;
	}

	private Entrega marcarNoRecibida(Long idEntrega, String justificacion) {
		validarId(idEntrega);
		Entrega entrega = entregaRepository.buscarEntregaPorId(idEntrega);
		entrega.marcarNoRecibida(justificacion);
		return entrega;
	}

	private Entrega construirEntregaDesdeRequest(EntregaRequest request, Long idEntrega) {
		return new Entrega(
				idEntrega,
				request.estadoEntrega(),
				request.direccionEntrega(),
				request.fechaEntrega(),
				request.justificacion(),
				request.fotos(),
				request.orden(),
				request.idsDonacionesResultantes(),
				request.idCamion(),
				request.idRuta(),
				request.idEntidadBeneficiaria(),
				new ArrayList<>()
		);
	}

	private List<HistorialEstadoEntrega> generarHistorialInicial(EstadoEntrega estadoEntrega) {
		List<HistorialEstadoEntrega> historial = new ArrayList<>();
		historial.add(new HistorialEstadoEntrega(estadoEntrega, LocalDateTime.now()));
		return historial;
	}

	private void validarRequestCreacion(EntregaRequest request) {
		if (request.idEntrega() == null || request.idEntrega() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entrega debe ser mayor a cero"
			);
		}

		validarRequestModificacion(request);
	}

	private void validarRequestModificacion(EntregaRequest request) {
		if (request.estadoEntrega() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El estado de la entrega es obligatorio"
			);
		}

		if (request.direccionEntrega() == null || request.direccionEntrega().isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La dirección de entrega es obligatoria"
			);
		}

		if (request.fechaEntrega() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La fecha de entrega es obligatoria"
			);
		}

		if (request.orden() == null || request.orden() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El orden de la entrega debe ser mayor a cero"
			);
		}

		if (request.idsDonacionesResultantes() == null || request.idsDonacionesResultantes().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La entrega debe tener al menos una donación resultante asociada"
			);
		}

		if (request.idCamion() == null || request.idCamion() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id del camión debe ser mayor a cero"
			);
		}

		if (request.idEntidadBeneficiaria() == null || request.idEntidadBeneficiaria() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entidad beneficiaria debe ser mayor a cero"
			);
		}
	}

	private void validarId(Long idEntrega) {
		if (idEntrega == null || idEntrega <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El id de la entrega debe ser mayor a cero"
			);
		}
	}
}