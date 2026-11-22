package ar.edu.utn.frba.dds.webclient.services.donante;


import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionPendienteDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonacionNuevaForm;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.DetalleDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.RecorridoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.ResumenDonacionesVista;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.TarjetaDonacionDonanteVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.EntregasPublicasApiService;
import ar.edu.utn.frba.dds.webclient.services.admin.DonacionNuevaAdminService;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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
	private final EntregasPublicasApiService entregasPublicasApiService;

	@Value("${donatrack.deposito.latitud}")
	private Double depositoLatitud;

	@Value("${donatrack.deposito.longitud}")
	private Double depositoLongitud;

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
				.map(donacion -> {
					DetalleDonacionVista detalle = armarDetalle(donacion);
					if (detalle.isEntregada()) {
						detalle.setRecorrido(recorrido(donacion).orElse(null));
					}
					return detalle;
				});
	}

	// Si logística no responde, el detalle se muestra igual, sin el mapa
	private Optional<RecorridoDonacionVista> recorrido(DonacionDonanteDTO donacion) {
		try {
			return entregasPublicasApiService.obtenerEntregasRecibidas().stream()
					.filter(entrega -> entrega.getIdsDonaciones() != null
							&& entrega.getIdsDonaciones().contains(donacion.getIdResultante()))
					.filter(entrega -> entrega.getEntidad() != null
							&& entrega.getEntidad().getLatitud() != null
							&& entrega.getEntidad().getLongitud() != null)
					.findFirst()
					.map(entrega -> armarRecorrido(donacion, entrega));
		} catch (ServicioException e) {
			return Optional.empty();
		}
	}

	private RecorridoDonacionVista armarRecorrido(DonacionDonanteDTO donacion, EntregaRecibidaDTO entrega) {
		EntregaRecibidaDTO.Entidad entidad = entrega.getEntidad();
		List<String> urls = entrega.getFotos() != null ? entrega.getFotos() : List.of();
		List<RecorridoDonacionVista.Foto> fotos = new ArrayList<>();
		for (int i = 0; i < urls.size(); i++) {
			String alt = urls.size() == 1
					? "Foto de la entrega en " + entidad.getRazonSocial()
					: "Foto " + (i + 1) + " de " + urls.size() + " de la entrega en " + entidad.getRazonSocial();
			fotos.add(new RecorridoDonacionVista.Foto(urls.get(i), alt));
		}

		String fecha = null;
		String fechaIso = null;
		String demora = null;
		if (entrega.getFechaRecepcion() != null) {
			fecha = entrega.getFechaRecepcion().format(FORMATO_FECHA);
			fechaIso = entrega.getFechaRecepcion().toLocalDate().toString();
			if (donacion.getFechaDonacion() != null) {
				long dias = ChronoUnit.DAYS.between(donacion.getFechaDonacion(), entrega.getFechaRecepcion().toLocalDate());
				demora = dias <= 0 ? "el mismo día que la dejaste"
						: dias == 1 ? "1 día después de que la dejaste"
						: dias + " días después de que la dejaste";
			}
		}

		return new RecorridoDonacionVista(entidad.getRazonSocial(), entidad.getDireccion(),
				entidad.getLatitud(), entidad.getLongitud(), depositoLatitud, depositoLongitud,
				fecha, fechaIso, demora, fotos);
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
		detalle.setEntregada(estado == EstadoDonacionVista.ENTREGADA);
		detalle.setEnCamino(estado == EstadoDonacionVista.EN_DEPOSITO || ESTADO_EN_CURSO.contains(donacion.getEstado()));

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

