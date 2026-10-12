package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.publico.GaleriaVista;
import ar.edu.utn.frba.dds.webclient.dto.views.publico.OpcionFiltroVista;
import ar.edu.utn.frba.dds.webclient.dto.views.publico.TarjetaGaleriaVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.utils.TituloEntrega;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GaleriaService {

  private static final DateTimeFormatter MES =
      DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));

  private final EntregasPublicasApiService entregasPublicasApiService;

  public GaleriaVista armar(String periodo, String entidad) {
    List<EntregaRecibidaDTO> entregas;
    try {
      entregas = entregasPublicasApiService.obtenerEntregasRecibidas();
    } catch (ServicioException e) {
      return GaleriaVista.conError();
    }

    List<EntregaRecibidaDTO> conFoto = entregas.stream()
        .filter(this::tieneFoto)
        .sorted(Comparator.comparing(EntregaRecibidaDTO::getFechaRecepcion,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .toList();

    List<YearMonth> meses = conFoto.stream()
        .map(this::mesDe)
        .filter(Objects::nonNull)
        .distinct()
        .sorted(Comparator.reverseOrder())
        .toList();
    Map<String, String> entidades = new LinkedHashMap<>();
    conFoto.stream()
        .map(EntregaRecibidaDTO::getEntidad)
        .filter(e -> e != null && e.getIdEntidad() != null && e.getRazonSocial() != null)
        .sorted(Comparator.comparing(EntregaRecibidaDTO.Entidad::getRazonSocial,
            String.CASE_INSENSITIVE_ORDER))
        .forEach(e -> entidades.putIfAbsent(e.getIdEntidad().toString(), e.getRazonSocial()));

    YearMonth mesElegido = meses.stream()
        .filter(mes -> mes.toString().equals(periodo))
        .findFirst()
        .orElse(null);
    String entidadElegida = entidades.containsKey(entidad) ? entidad : null;

    List<TarjetaGaleriaVista> tarjetas = conFoto.stream()
        .filter(entrega -> mesElegido == null || mesElegido.equals(mesDe(entrega)))
        .filter(entrega -> entidadElegida == null || entidadElegida.equals(idEntidadDe(entrega)))
        .map(this::tarjeta)
        .toList();

    List<OpcionFiltroVista> opcionesPeriodo = meses.stream()
        .map(mes -> new OpcionFiltroVista(mes.toString(), conMayuscula(MES.format(mes)),
            mes.equals(mesElegido)))
        .toList();
    List<OpcionFiltroVista> opcionesEntidad = entidades.entrySet().stream()
        .map(e -> new OpcionFiltroVista(e.getKey(), e.getValue(),
            e.getKey().equals(entidadElegida)))
        .toList();

    return new GaleriaVista(titulo(tarjetas.size(), mesElegido), tarjetas, opcionesPeriodo,
        opcionesEntidad, mesElegido != null || entidadElegida != null, false);
  }

  private boolean tieneFoto(EntregaRecibidaDTO entrega) {
    return entrega.getFotos() != null && !entrega.getFotos().isEmpty();
  }

  private YearMonth mesDe(EntregaRecibidaDTO entrega) {
    return entrega.getFechaRecepcion() != null ? YearMonth.from(entrega.getFechaRecepcion()) : null;
  }

  private String idEntidadDe(EntregaRecibidaDTO entrega) {
    return entrega.getEntidad() != null && entrega.getEntidad().getIdEntidad() != null
        ? entrega.getEntidad().getIdEntidad().toString()
        : null;
  }

  private TarjetaGaleriaVista tarjeta(EntregaRecibidaDTO entrega) {
    String titulo = TituloEntrega.de(entrega);
    EntregaRecibidaDTO.Entidad entidad = entrega.getEntidad();
    String razonSocial = entidad != null ? entidad.getRazonSocial() : null;
    String direccion = entidad != null ? entidad.getDireccion() : null;
    List<String> urls = entrega.getFotos();

    List<TarjetaGaleriaVista.Foto> fotos = new ArrayList<>();
    fotos.add(new TarjetaGaleriaVista.Foto(urls.get(0), razonSocial != null
        ? "Foto de la entrega " + titulo + ", recibida por " + razonSocial
        : "Foto de la entrega " + titulo));
    for (int i = 1; i < urls.size(); i++) {
      fotos.add(new TarjetaGaleriaVista.Foto(urls.get(i),
          "Foto " + (i + 1) + " de " + urls.size() + " de la entrega " + titulo));
    }
    return new TarjetaGaleriaVista(titulo, razonSocial, direccion, entrega.getFechaRecepcion(),
        fotos);
  }

  private String titulo(int cantidad, YearMonth mes) {
    String entregas = cantidad == 1 ? "1 entrega" : cantidad + " entregas";
    return mes != null ? entregas + " en " + MES.format(mes) : entregas;
  }

  private String conMayuscula(String texto) {
    return texto.substring(0, 1).toUpperCase(Locale.forLanguageTag("es-AR")) + texto.substring(1);
  }
}
