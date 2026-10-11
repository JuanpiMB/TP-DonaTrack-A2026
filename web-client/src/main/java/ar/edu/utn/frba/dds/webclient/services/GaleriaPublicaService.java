package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.publico.TarjetaGaleriaVista;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class GaleriaPublicaService {

	private static final DateTimeFormatter FORMATO_FECHA =
			DateTimeFormatter.ofPattern("dd/MM/yyyy");

	// Las más recientes primero, igual que el mapa de la landing.
	public List<TarjetaGaleriaVista> tarjetas(List<EntregaRecibidaDTO> entregas) {
		return entregas.stream()
				.sorted(Comparator.comparing(EntregaRecibidaDTO::getFechaRecepcion,
						Comparator.nullsLast(Comparator.reverseOrder())))
				.map(GaleriaPublicaService::armarTarjeta)
				.toList();
	}

	private static TarjetaGaleriaVista armarTarjeta(EntregaRecibidaDTO entrega) {
		return new TarjetaGaleriaVista(
				primeraFoto(entrega),
				bienes(entrega),
				lugar(entrega),
				entrega.getFechaRecepcion() != null
						? entrega.getFechaRecepcion().format(FORMATO_FECHA)
						: null,
				entrega.getFechaRecepcion() != null
						? entrega.getFechaRecepcion().toLocalDate().toString()
						: null);
	}

	// La entidad puede subir varias fotos; en la grilla mostramos la primera.
	private static String primeraFoto(EntregaRecibidaDTO entrega) {
		if (entrega.getFotos() == null) {
			return null;
		}
		return entrega.getFotos().stream()
				.filter(Objects::nonNull)
				.filter(foto -> !foto.isBlank())
				.findFirst()
				.orElse(null);
	}

	// "200 paquetes de fideos"; si la entrega tiene varios bienes los juntamos.
	private static String bienes(EntregaRecibidaDTO entrega) {
		if (entrega.getBienes() == null || entrega.getBienes().isEmpty()) {
			return "Donación entregada";
		}
		return entrega.getBienes().stream()
				.filter(Objects::nonNull)
				.map(bien -> bien.getCantidad() != null
						? bien.getCantidad() + " " + bien.getDescripcion()
						: bien.getDescripcion())
				.filter(Objects::nonNull)
				.collect(Collectors.joining(" · "));
	}

	private static String lugar(EntregaRecibidaDTO entrega) {
		if (entrega.getEntidad() == null) {
			return null;
		}
		String razonSocial = entrega.getEntidad().getRazonSocial();
		String direccion = entrega.getEntidad().getDireccion();
		if (direccion == null || direccion.isBlank()) {
			return razonSocial;
		}
		return razonSocial + " · " + direccion;
	}
}