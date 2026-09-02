package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NecesidadService {
	private NecesidadRepository necesidadRepository;
	private EntidadBeneficiariaService entidadBeneficiariaService;
	private SubcategoriaService subcategoriaService;

	public NecesidadService(NecesidadRepository necesidadRepository, EntidadBeneficiariaService entidadBeneficiariaService, SubcategoriaService subcategoriaService){
		this.necesidadRepository = necesidadRepository;
		this.entidadBeneficiariaService = entidadBeneficiariaService;
		this.subcategoriaService = subcategoriaService;
	}

	public List<Necesidad> obtenerNecesidades(UUID idEntidad){
		return necesidadRepository.buscarPorEntidad(idEntidad);
	}

	public Necesidad crearNecesidad(UUID idEntidad, NecesidadRequest request) {
		this.validarNecesidadBody(request);

		EntidadBeneficiaria entidadEncontrada = entidadBeneficiariaService.obtenerEntidad(idEntidad);
		if (entidadEncontrada == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe una entidad con ese ID");
		}

		// Buscamos la subcategoría principal de la necesidad
		String nombreSubcatPrincipal = request.subcategoria().getNombre();
		UUID idCategoriaPrincipal = request.subcategoria().getCategoria().getId_categoria();

		List<Subcategoria> subcategoriasPrincipales = subcategoriaService.obtenerPorCategoria(idCategoriaPrincipal);
		Subcategoria subcategoriaEncontrada = subcategoriasPrincipales.stream()
				.filter(s -> s.getNombre().equals(nombreSubcatPrincipal))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La subcategoría principal no existe"));

		if (request.bienesPedidos() != null) {
			for (BienPedido bien : request.bienesPedidos()) {
				String nombreSubcatBien = bien.getBienSolicitado().getSubcategoria().getNombre();
				UUID idCatBien = bien.getBienSolicitado().getSubcategoria().getCategoria().getId_categoria();

				List<Subcategoria> subcatsDelBien = subcategoriaService.obtenerPorCategoria(idCatBien);

				Subcategoria subcatBienPersistida = subcatsDelBien.stream()
						.filter(s -> s.getNombre().equals(nombreSubcatBien))
						.findFirst()
						.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La subcategoría del bien '" + bien.getBienSolicitado().getSubcategoria().getNombre() + "' no existe"));

				bien.getBienSolicitado().setSubcategoria(subcatBienPersistida);
			}
		}

		Necesidad necesidad = new Necesidad(entidadEncontrada, subcategoriaEncontrada, request.descripcion(), request.bienesPedidos(), request.periodo(), request.esExtraordinaria());

		entidadEncontrada.agregarNecesidad(necesidad);
		return necesidadRepository.save(necesidad);
	}

	@Transactional
	public Necesidad modificarNecesidad(UUID idEntidad, UUID idNecesidad, NecesidadRequest request){
		this.validarNecesidadBody(request);

		Necesidad necesidadExistente = this.buscarNecesidadPorId(idNecesidad);

		if (!necesidadExistente.getEntidad().getId_entidad_beneficiaria().equals(idEntidad)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La necesidad no pertenece a esta entidad");
		}

		necesidadExistente.setDescripcion(request.descripcion());
		necesidadExistente.setPeriodo(request.periodo());
		necesidadExistente.setEsExtraordinaria(request.esExtraordinaria());

		if (request.subcategoria() != null) {
			necesidadExistente.setSubcategoria(request.subcategoria());
		}

		if (request.bienesPedidos() != null && !request.bienesPedidos().isEmpty()) {
			necesidadExistente.setBienesPedidos(request.bienesPedidos());
		}

		// Se ejecuta un save automaticamente
		return necesidadRepository.save(necesidadExistente);
	}

	public Necesidad eliminarNecesidad(UUID idEntidad, UUID id){
		if(id == null){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la necesidad debe ser mayor a 0");
		}

		Necesidad necesidadAEliminar = this.buscarNecesidadPorId(id);

		if (!necesidadAEliminar.getEntidad().getId_entidad_beneficiaria().equals(idEntidad)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La necesidad no pertenece a esta entidad");
		}

		necesidadRepository.deleteById(id);

		return necesidadAEliminar;
	}

	private Necesidad buscarNecesidadPorId(UUID id){
		return necesidadRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La necesidad no fue encontrada"));
	}

	public void validarNecesidadBody(NecesidadRequest request) {
		if (request.descripcion() == null || request.descripcion().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripción no puede estar vacía");
		}
		if (!request.esExtraordinaria() && request.periodo() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las necesidades recurrentes deben tener un periodo");
		}
	}
}
