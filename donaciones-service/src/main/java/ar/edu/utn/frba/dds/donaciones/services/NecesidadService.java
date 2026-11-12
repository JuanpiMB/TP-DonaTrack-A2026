
package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;

import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NecesidadService {

	private final NecesidadRepository necesidadRepository;
	private final EntidadBeneficiariaService entidadBeneficiariaService;
	private final SubcategoriaService subcategoriaService;
	private final ValidadorSolicitudes validadorSolicitudes;

	public NecesidadService(
			NecesidadRepository necesidadRepository,
			EntidadBeneficiariaService entidadBeneficiariaService,
			SubcategoriaService subcategoriaService,
			ValidadorSolicitudes validadorSolicitudes) {

		this.necesidadRepository = necesidadRepository;
		this.entidadBeneficiariaService = entidadBeneficiariaService;
		this.subcategoriaService = subcategoriaService;
		this.validadorSolicitudes = validadorSolicitudes;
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

		Subcategoria subcategoriaEncontrada = resolverSubcategorias(request);

		// CREAR Y GUARDAR NECESIDAD

		Necesidad necesidad = new Necesidad(
				entidadEncontrada,
				subcategoriaEncontrada,
				request.descripcion(),
				request.bienesPedidos(),
				request.periodo(),
				request.esExtraordinaria()
		);
		necesidad.setMotivo(motivoDe(request));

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

		Subcategoria subcategoria = resolverSubcategorias(request);
		necesidadExistente.setDescripcion(request.descripcion());
		necesidadExistente.setPeriodo(request.periodo());
		necesidadExistente.setEsExtraordinaria(request.esExtraordinaria());
		necesidadExistente.setMotivo(motivoDe(request));
		necesidadExistente.setSubcategoria(subcategoria);
		necesidadExistente.setBienesPedidos(request.bienesPedidos());

		return necesidadRepository.save(necesidadExistente);
	}

	private static String motivoDe(NecesidadRequest request) {
		return request.esExtraordinaria() ? request.motivo().trim() : null;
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

	private Subcategoria resolverSubcategorias(NecesidadRequest request) {
		Subcategoria principal = subcategoriaService.resolverReferencia(
				request.subcategoria(), "subcategoria");
		for (int i = 0; i < request.bienesPedidos().size(); i++) {
			BienPedido pedido = request.bienesPedidos().get(i);
			pedido.getBienSolicitado().setSubcategoria(subcategoriaService.resolverReferencia(
					pedido.getBienSolicitado().getSubcategoria(),
					"bienesPedidos[" + i + "].bienSolicitado.subcategoria"));
		}
		return principal;
	}

	// BUSCAR NECESIDAD

	@Transactional
	public void simularFinDePeriodo(UUID idEntidad, UUID idNecesidad) {
		Necesidad necesidad = this.buscarNecesidadPorId(idNecesidad);

		if (!necesidad.getEntidad().getId_entidad_beneficiaria().equals(idEntidad)) {
			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"La necesidad no pertenece a esta entidad"
			);
		}

		if (necesidad.isEsExtraordinaria() || necesidad.getPeriodo() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Solo las necesidades recurrentes tienen períodos"
			);
		}

		necesidad.retrocederPeriodo(LocalDate.now());
		necesidadRepository.save(necesidad);
	}

	private Necesidad buscarNecesidadPorId(UUID id) {

		return necesidadRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"La necesidad no fue encontrada"
				));
	}

	// VALIDAR NECESIDAD

	public void validarNecesidadBody(NecesidadRequest request) {
		validadorSolicitudes.validarNecesidad(request);
	}
}
