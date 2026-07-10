package ar.edu.utn.frba.dds.logistica.repositories;

import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
@Data
public class EntregaRepository {

	@NonNull
	private List<Entrega> entregas = new ArrayList<>();

	public List<Entrega> obtenerEntregas() {
		return entregas;
	}

	public Entrega buscarEntregaPorId(Long idEntrega) {
		return entregas.stream()
				.filter(entrega -> entrega.getIdEntrega().equals(idEntrega))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"La entrega no fue encontrada"
				));
	}

	public Entrega guardarEntrega(Entrega entrega) {
		entregas.add(entrega);
		return entrega;
	}

	public Entrega modificarEntrega(Entrega datos) {
		Entrega entrega = buscarEntregaPorId(datos.getIdEntrega());

		entrega.setEstadoEntrega(datos.getEstadoEntrega());
		entrega.setDireccionEntrega(datos.getDireccionEntrega());
		entrega.setFechaEntrega(datos.getFechaEntrega());
		entrega.setJustificacion(datos.getJustificacion());
		entrega.setFotos(datos.getFotos());
		entrega.setOrden(datos.getOrden());
		entrega.setIdsDonacionesResultantes(datos.getIdsDonacionesResultantes());
		entrega.setIdCamion(datos.getIdCamion());
		entrega.setIdRuta(datos.getIdRuta());
		entrega.setIdEntidadBeneficiaria(datos.getIdEntidadBeneficiaria());
		entrega.setHistorial(datos.getHistorial());

		return entrega;
	}

	public Entrega eliminarEntrega(Long idEntrega) {
		Entrega entrega = buscarEntregaPorId(idEntrega);
		entregas.remove(entrega);
		return entrega;
	}

	public boolean existeEntregaConId(Long idEntrega) {
		return entregas.stream().anyMatch(entrega -> entrega.getIdEntrega().equals(idEntrega));
	}
}