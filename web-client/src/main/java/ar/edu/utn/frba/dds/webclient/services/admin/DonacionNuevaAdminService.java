package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.PaginaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienADonarDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DocumentoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionNuevaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonanteResumenDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.BienNuevoForm;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.BusquedaDonantesVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonacionNuevaForm;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonanteOpcionVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DonacionNuevaAdminService {

    private static final Set<String> UNIDADES = Set.of("unidades", "kilogramos", "paquetes", "litros");
    private static final String ELEGIR = "Elegí una opción de la lista.";
    private static final Set<String> TIPOS_FOTO = Set.of("image/jpeg", "image/png", "image/webp");

    private final DonacionesApiService donacionesApiService;

    @Value("${donaciones.fotos.tamanio-maximo}")
    private DataSize tamanioMaximoFoto;

    public BusquedaDonantesVista buscarDonantes(String buscar, int pagina) {
        String texto = buscar == null ? null : buscar.trim();
        PaginaDTO<DonanteResumenDTO> resultado = donacionesApiService.buscarDonantes(texto, Math.max(pagina, 0));
        return new BusquedaDonantesVista(texto,
                resultado.getContenido().stream().map(this::opcion).toList(),
                resultado.getPagina(),
                resultado.getTotalPaginas(),
                resultado.getTotalElementos());
    }

    public Optional<DonanteOpcionVista> donante(UUID id) {
        return donacionesApiService.obtenerDonantesPorIds(List.of(id)).stream()
                .findFirst()
                .map(this::opcion);
    }

    public List<CategoriaDTO> categorias() {
        return donacionesApiService.obtenerCategorias().stream()
                .sorted(Comparator.comparing(CategoriaDTO::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public void registrar(DonacionNuevaForm form) {
        DonacionNuevaDTO donacion = validar(form);
        donacionesApiService.crearDonacion(donacion, fotos(form));
    }

    // La clave lleva la posición del bien, la misma que tiene en la lista que se manda
    public Map<String, MultipartFile> fotos(DonacionNuevaForm form) {
        List<BienNuevoForm> bienes = bienesCargados(form);
        Map<String, MultipartFile> fotos = new LinkedHashMap<>();
        for (int i = 0; i < bienes.size(); i++) {
            if (tieneFoto(bienes.get(i))) {
                fotos.put("foto_" + i, bienes.get(i).getFoto());
            }
        }
        return fotos;
    }

    private static List<BienNuevoForm> bienesCargados(DonacionNuevaForm form) {
        return form.getBienes().stream().filter(Objects::nonNull).toList();
    }

    private static boolean tieneFoto(BienNuevoForm bien) {
        return bien.getFoto() != null && !bien.getFoto().isEmpty();
    }

    public DonacionNuevaDTO validar(DonacionNuevaForm form) {
        List<CategoriaDTO> categorias = donacionesApiService.obtenerCategorias();
        Map<String, String> errores = new LinkedHashMap<>();

        UUID donanteId = uuid(form.getDonanteId());
        if (donanteId == null) {
            errores.put("donanteId", ELEGIR);
        }
        if (vacio(form.getDescripcionGeneral())) {
            errores.put("descripcionGeneral", "Escribí una descripción, aunque sea breve.");
        }

        List<BienADonarDTO> items = new ArrayList<>();
        List<BienNuevoForm> bienes = bienesCargados(form);
        for (int i = 0; i < bienes.size(); i++) {
            items.add(item(bienes.get(i), "bienes[" + i + "].", categorias, errores));
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        return new DonacionNuevaDTO(donanteId, form.getDescripcionGeneral().trim(), items);
    }

    private BienADonarDTO item(BienNuevoForm bien, String prefijo, List<CategoriaDTO> categorias,
                               Map<String, String> errores) {
        if (vacio(bien.getDescripcion())) {
            errores.put(prefijo + "descripcion", "Escribí una descripción, aunque sea breve.");
        }

        Optional<CategoriaDTO> categoria = categorias.stream()
                .filter(c -> c.getIdCategoria().toString().equals(bien.getCategoria()))
                .findFirst();
        if (categoria.isEmpty()) {
            errores.put(prefijo + "categoria", ELEGIR);
        }

        Optional<SubcategoriaDTO> subcategoria = categoria.stream()
                .flatMap(c -> Objects.requireNonNullElse(c.getSubcategorias(), List.<SubcategoriaDTO>of()).stream())
                .filter(s -> s.getIdSubcategoria().toString().equals(bien.getSubcategoria()))
                .findFirst();
        if (categoria.isPresent() && subcategoria.isEmpty()) {
            errores.put(prefijo + "subcategoria", ELEGIR);
        }

        Integer cantidad = entero(bien.getCantidad());
        if (cantidad == null || cantidad <= 0) {
            errores.put(prefijo + "cantidad", "Ingresá una cantidad mayor a cero.");
        }
        if (!UNIDADES.contains(String.valueOf(bien.getUnidad()))) {
            errores.put(prefijo + "unidad", ELEGIR);
        }

        Double pesoKg = decimal(bien.getPesoKg());
        if (pesoKg == null || pesoKg <= 0) {
            errores.put(prefijo + "pesoKg", "Ingresá el peso de cada unidad, mayor a cero.");
        }
        Double volumenM3 = decimal(bien.getVolumenM3());
        if (volumenM3 == null || volumenM3 <= 0) {
            errores.put(prefijo + "volumenM3", "Ingresá el volumen de cada unidad, mayor a cero.");
        }

        LocalDate vencimiento = null;
        if (!vacio(bien.getVencimiento())) {
            try {
                vencimiento = LocalDate.parse(bien.getVencimiento());
                if (vencimiento.isBefore(LocalDate.now())) {
                    errores.put(prefijo + "vencimiento", "La fecha de vencimiento ya pasó.");
                }
            } catch (DateTimeParseException e) {
                errores.put(prefijo + "vencimiento", "Ingresá una fecha válida.");
            }
        }

        if (tieneFoto(bien)) {
            String tipo = String.valueOf(bien.getFoto().getContentType()).toLowerCase(Locale.ROOT);
            if (!TIPOS_FOTO.contains(tipo)) {
                errores.put(prefijo + "foto", "Subí una imagen JPG, PNG o WEBP.");
            } else if (bien.getFoto().getSize() > tamanioMaximoFoto.toBytes()) {
                errores.put(prefijo + "foto",
                        "La foto puede pesar hasta " + tamanioMaximoFoto.toMegabytes() + " MB.");
            }
        }

        BienDTO datosBien = new BienDTO();
        datosBien.setDescripcion(vacio(bien.getDescripcion()) ? null : bien.getDescripcion().trim());
        datosBien.setUnidad(bien.getUnidad());
        datosBien.setSubcategoria(subcategoria.orElse(null));
        datosBien.setEsPerecedero(vencimiento != null);
        datosBien.setPesoKg(pesoKg);
        datosBien.setVolumenM3(volumenM3);

        BienADonarDTO item = new BienADonarDTO();
        item.setBien(datosBien);
        item.setCantidad(cantidad);
        item.setEsUsado("usado".equals(bien.getEstado()));
        item.setFechaDeVencimiento(vencimiento);
        return item;
    }

    private DonanteOpcionVista opcion(DonanteResumenDTO donante) {
        String nombre = Objects.requireNonNullElse(donante.getRazonSocial(),
                Objects.requireNonNullElse(donante.getNombre(), "Donante sin nombre"));
        String tipo = "JURIDICO".equals(donante.getTipo()) ? "Organización" : "Persona";
        DocumentoDTO documento = donante.getDocumento();
        String detalle = documento == null
                ? tipo
                : documento.getTipo() + " " + documento.getNumero() + " · " + tipo;
        return new DonanteOpcionVista(donante.getId(), nombre, detalle);
    }

    private static UUID uuid(String valor) {
        try {
            return vacio(valor) ? null : UUID.fromString(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Integer entero(String valor) {
        try {
            return vacio(valor) ? null : Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double decimal(String valor) {
        try {
            return vacio(valor) ? null : Double.valueOf(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
