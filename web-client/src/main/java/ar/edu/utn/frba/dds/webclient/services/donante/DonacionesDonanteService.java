package ar.edu.utn.frba.dds.webclient.services.donante;


import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionPendienteDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonacionNuevaForm;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.DetalleDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.ResumenDonacionesVista;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.TarjetaDonacionDonanteVista;
import ar.edu.utn.frba.dds.webclient.services.admin.DonacionNuevaAdminService;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import java.time.format.DateTimeFormatter;
import java.util.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonacionesDonanteService {
	private static final String PREFIJO_CATEGORIA = "categoria:";
	private static final String PREFIJO_SUBCATEGORIA = "subcategoria:";

	private static final Set<String> ESTADO_EN_CURSO =
			Set.of("ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO");

	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_MES =
				DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));

	private final DonacionesApiService donacionesApiService;
	private final DonacionNuevaAdminService donacionNuevaAdminService;

	//-------------------------CARGA DE DONACION-----------------------
	// Mismas validaciones que el alta del admin; el donante siempre es el de la sesión.
	// Queda pendiente hasta que el admin confirma que los bienes llegaron al depósito.

	public void cargarPendiente(UUID idDonante, DonacionNuevaForm form){
		form.setDonanteId(idDonante.toString());
		donacionesApiService.cargarDonacionPendiente(donacionNuevaAdminService.validar(form),
				donacionNuevaAdminService.fotos(form));
	}

	public List<DonacionPendienteDTO> pendientes(){
		return donacionesApiService.obtenerMisDonacionesPendientes();
	}

	//-------------------------LO QUE TIENE QUE TRAER-----------------------

	public List<DonacionDonanteDTO> donacionesDe(UUID idDonante){
		return donacionesApiService.obtenerDonacionesDeDonante(idDonante);
	}

	public List<CategoriaDTO> categorias(){
		return donacionesApiService.obtenerCategorias();
	}

	// El backend no expone el detalle de una resultante sola: traemos la lista del donante
	// (que ya valida que sea suya) y buscamos la que pidieron.
	public Optional<DetalleDonacionVista> detalle(UUID idDonante, UUID idResultante){
		return donacionesDe(idDonante).stream()
				.filter(donacion -> idResultante.equals(donacion.getIdResultante()))
				.findFirst()
				.map(this::armarDetalle);
	}

	//-----------------------------FILTROS--------------------------------
	// No filtra en el back, solo los envia, los recibimos aca y es aca donde las filtramos
	// Como lo enviamos desglosado: si el bien son fideos llega como "categoria: Alimentos" y "subcateogria : Fideos Secos"

	public List<DonacionDonanteDTO> filtrar(List<DonacionDonanteDTO> donaciones, String estado, String bien){
		return donaciones.stream()
				.filter(donacion->vacio(estado) || estado.equals(donacion.getEstado()))
				.filter(donacion-> coincideBien(donacion, bien))
				.toList();
	}

	private static boolean vacio(String texto){
		return texto == null || texto.isBlank();
	}

	private static boolean coincideBien(DonacionDonanteDTO donacion, String bien){
		if(vacio(bien)){
			return true;
		}
		if(bien.startsWith(PREFIJO_CATEGORIA)){
			return bien.substring(PREFIJO_CATEGORIA.length()).equals(donacion.getCategoria());
		}
		if(bien.startsWith(PREFIJO_SUBCATEGORIA)){
			return bien.substring(PREFIJO_SUBCATEGORIA.length()).equals(donacion.getSubcategoria());
		}
		return true;
	}

	//----------------------- CONVERTIDOR A TARJETAS -----------------------------

	public List<TarjetaDonacionDonanteVista> tarjetas(List<DonacionDonanteDTO> donaciones){
		return donaciones.stream().map(this::armarTarjeta).toList();
	}

	public TarjetaDonacionDonanteVista armarTarjeta(DonacionDonanteDTO donacion){
		EstadoDonacionVista estado = EstadoDonacionVista.valueOf(donacion.getEstado());

		TarjetaDonacionDonanteVista tarjeta = new TarjetaDonacionDonanteVista();
		tarjeta.setIdResultante(donacion.getIdResultante());
		tarjeta.setCantidad(cantidad(donacion));
		tarjeta.setCategoria(donacion.getCategoria());
		tarjeta.setTitulo(Objects.requireNonNullElse(donacion.getDescripcion(), donacion.getSubcategoria()));
		tarjeta.setEntidad(donacion.getEntidad());
		tarjeta.setEstadoTexto(estado.getTexto());
		tarjeta.setEstadoClase(estado.getClaseCss());
		if(donacion.getFechaDonacion() != null){
			tarjeta.setFecha(donacion.getFechaDonacion().format(FORMATO_FECHA));
			tarjeta.setFechaIso(donacion.getFechaDonacion().toString());
		}
		return tarjeta;
	}

	public DetalleDonacionVista armarDetalle(DonacionDonanteDTO donacion){
		EstadoDonacionVista estado = EstadoDonacionVista.valueOf(donacion.getEstado());

		DetalleDonacionVista detalle = new DetalleDonacionVista();
		detalle.setIdResultante(donacion.getIdResultante());
		detalle.setTitulo(Objects.requireNonNullElse(donacion.getDescripcion(), donacion.getSubcategoria()));
		detalle.setEstadoTexto(estado.getTexto());
		detalle.setEstadoClase(estado.getClaseCss());

		detalle.setDescripcion(donacion.getDescripcion());
		detalle.setCategoria(donacion.getCategoria());
		detalle.setSubcategoria(donacion.getSubcategoria());
		detalle.setCantidad(cantidad(donacion));
		detalle.setEstadoBienes(Boolean.TRUE.equals(donacion.getEsUsado()) ? "Usados" : "Nuevos");

		if(donacion.getFechaDonacion() != null){
			detalle.setFecha(donacion.getFechaDonacion().format(FORMATO_FECHA));
			detalle.setFechaIso(donacion.getFechaDonacion().toString());
		}
		return detalle;
	}

	public String cantidad(DonacionDonanteDTO donacion){
		String unidad = Objects.requireNonNullElse(donacion.getUnidad(), "unidades");
		String texto = donacion.getCantidad() + " " + unidad;
		return Boolean.TRUE.equals(donacion.getEsUsado()) ? texto + " (usadas)" : texto;
	}

	//--------------------------------SUMAS Y CUENTAS--------------------------------

	public ResumenDonacionesVista resumen(List<DonacionDonanteDTO> todas, List<DonacionDonanteDTO> filtradas){
		String desde = todas.stream()
				.map(DonacionDonanteDTO :: getFechaDonacion)
				.filter(Objects :: nonNull)
				.min(Comparator.naturalOrder())
				.map(fecha->fecha.format(FORMATO_MES))
				.orElse(null);

		long entidadesAyudadas = todas.stream()
				.filter(donacion->"ENTREGADA".equals(donacion.getEstado()))
				.map(DonacionDonanteDTO::getIdEntidad)
				.filter(Objects::nonNull)
				.distinct()
				.count();

		long encurso = filtradas.stream()
				.filter(donacion-> ESTADO_EN_CURSO.contains(donacion.getEstado()))
				.count();

		return new ResumenDonacionesVista(todas.size(), desde, entidadesAyudadas, filtradas.size(),encurso);
	}
}

