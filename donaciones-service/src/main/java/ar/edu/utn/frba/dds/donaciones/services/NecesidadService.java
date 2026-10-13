
package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NecesidadService {

	private NecesidadRepository necesidadRepository;
	private EntidadBeneficiariaService entidadBeneficiariaService;
	private SubcategoriaService subcategoriaService;

	public NecesidadService(
			NecesidadRepository necesidadRepository,
			EntidadBeneficiariaService entidadBeneficiariaService,
			SubcategoriaService subcategoriaService) {

		this.necesidadRepository = necesidadRepository;
		this.entidadBeneficiariaService = entidadBeneficiariaService;
		this.subcategoriaService = subcategoriaService;
	}

	@Transactional
	public List<Necesidad> obtenerNecesidades(UUID idEntidad) {
		return alDia(necesidadRepository.buscarPorEntidad(idEntidad));
	}

	@Transactional
	public List<Necesidad> obtenerNecesidadesActivas() {
		return alDia(necesidadRepository.findAll()).stream()
				.filter(necesidad -> !necesidad.estaSatisfecha())
				.toList();
	}

	// Las recurrentes que cambiaron de período arrancan de cero antes de mostrarse o compararse
	private List<Necesidad> alDia(List<Necesidad> necesidades) {
		LocalDate hoy = LocalDate.now();
		necesidades.forEach(necesidad -> necesidad.ponerAlDia(hoy));
		return necesidadRepository.saveAll(necesidades);
	}

	// CREAR NECESIDAD

	@Transactional
	public Necesidad crearNecesidad(
			UUID idEntidad,
			NecesidadRequest request) {

		this.validarNecesidadBody(request);

		EntidadBeneficiaria entidadEncontrada =
				entidadBeneficiariaService.obtenerEntidad(idEntidad);

		if (entidadEncontrada == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"No existe una entidad con ese ID"
			);
		}

		// BUSCAR SUBCATEGORIA PRINCIPAL POR UUID

		if (request.subcategoria() == null
				|| request.subcategoria().getId_subcategoria() == null) {

			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La necesidad debe tener una subcategoría válida"
			);
		}

		Subcategoria subcategoriaEncontrada =
				obtenerSubcategoriaPersistida(
						request.subcategoria().getId_subcategoria()
				);

		// RESOLVER SUBCATEGORIAS DE LOS BIENES POR UUID

		if (request.bienesPedidos() != null) {

			for (BienPedido bien : request.bienesPedidos()) {

				if (bien == null
						|| bien.getBienSolicitado() == null
						|| bien.getBienSolicitado().getSubcategoria() == null
						|| bien.getBienSolicitado()
						.getSubcategoria()
						.getId_subcategoria() == null) {

					throw new ResponseStatusException(
							HttpStatus.BAD_REQUEST,
							"Cada bien debe tener una subcategoría válida"
					);
				}

				UUID idSubcategoriaBien =
						bien.getBienSolicitado()
								.getSubcategoria()
								.getId_subcategoria();

				Subcategoria subcategoriaPersistida =
						obtenerSubcategoriaPersistida(idSubcategoriaBien);

				bien.getBienSolicitado().setSubcategoria(
						subcategoriaPersistida
				);
			}
		}

		// CREAR Y GUARDAR NECESIDAD

		Necesidad necesidad = new Necesidad(
				entidadEncontrada,
				subcategoriaEncontrada,
				request.descripcion(),
				request.bienesPedidos(),
				request.periodo(),
				request.esExtraordinaria()
		);

		entidadEncontrada.agregarNecesidad(necesidad);

		return necesidadRepository.save(necesidad);
	}

	// MODIFICAR NECESIDAD

	@Transactional
	public Necesidad modificarNecesidad(
			UUID idEntidad,
			UUID idNecesidad,
			NecesidadRequest request) {

		this.validarNecesidadBody(request);

		Necesidad necesidadExistente =
				this.buscarNecesidadPorId(idNecesidad);

		if (!necesidadExistente.getEntidad()
				.getId_entidad_beneficiaria()
				.equals(idEntidad)) {

			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"La necesidad no pertenece a esta entidad"
			);
		}

		necesidadExistente.setDescripcion(request.descripcion());
		necesidadExistente.setPeriodo(request.periodo());
		necesidadExistente.setEsExtraordinaria(
				request.esExtraordinaria()
		);

		if (request.subcategoria() != null) {
			necesidadExistente.setSubcategoria(
					request.subcategoria()
			);
		}

		if (request.bienesPedidos() != null
				&& !request.bienesPedidos().isEmpty()) {

			necesidadExistente.setBienesPedidos(
					request.bienesPedidos()
			);
		}

		return necesidadRepository.save(necesidadExistente);
	}

	// ELIMINAR NECESIDAD

	public Necesidad eliminarNecesidad(
			UUID idEntidad,
			UUID id) {

		if (id == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"El ID de la necesidad es obligatorio"
			);
		}

		Necesidad necesidadAEliminar =
				this.buscarNecesidadPorId(id);

		if (!necesidadAEliminar.getEntidad()
				.getId_entidad_beneficiaria()
				.equals(idEntidad)) {

			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"La necesidad no pertenece a esta entidad"
			);
		}

		necesidadRepository.deleteById(id);

		return necesidadAEliminar;
	}

	// BUSCAR SUBCATEGORIA REAL EN MYSQL

	private Subcategoria obtenerSubcategoriaPersistida(
			UUID idSubcategoria) {

		try {
			return subcategoriaService.obtenerPorId(idSubcategoria);

		} catch (EntityNotFoundException e) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"No existe la subcategoría con ID: "
							+ idSubcategoria,
					e
			);
		}
	}

	// BUSCAR NECESIDAD

	private Necesidad buscarNecesidadPorId(UUID id) {

		return necesidadRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"La necesidad no fue encontrada"
				));
	}

	// VALIDAR NECESIDAD

	public void validarNecesidadBody(NecesidadRequest request) {

		if (request == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Los datos de la necesidad son obligatorios"
			);
		}

		if (request.descripcion() == null
				|| request.descripcion().trim().isEmpty()) {

			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"La descripción no puede estar vacía"
			);
		}

		if (!request.esExtraordinaria()
				&& request.periodo() == null) {

			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Las necesidades recurrentes deben tener un período"
			);
		}
	}
}
