package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.HistorialEstadoDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.DetalleDonacionEntidadVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.PasoTrazabilidadVista;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.utils.Medidas;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DetalleDonacionEntidadService {

  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final DateTimeFormatter FECHA_HORA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");

  private static final List<EstadoDonacionVista> RECORRIDO = List.of(
      EstadoDonacionVista.EN_DEPOSITO,
      EstadoDonacionVista.ASIGNACION_REALIZADA,
      EstadoDonacionVista.LISTA_PARA_ENTREGAR,
      EstadoDonacionVista.EN_TRASLADO,
      EstadoDonacionVista.ENTREGADA);

  private static final Map<EstadoDonacionVista, String> TEXTO_ALCANZADO = Map.of(
      EstadoDonacionVista.EN_DEPOSITO,
      "La donación está en el depósito de la organización.",
      EstadoDonacionVista.ASIGNACION_REALIZADA,
      "La donación fue asignada a tu organización.",
      EstadoDonacionVista.LISTA_PARA_ENTREGAR,
      "La donación fue incluida en una ruta de reparto y quedó preparada para salir del depósito.",
      EstadoDonacionVista.EN_TRASLADO,
      "El camión inició el recorrido hacia tu organización.",
      EstadoDonacionVista.ENTREGADA,
      "Confirmaste que recibiste la donación.",
      EstadoDonacionVista.ENTREGA_FALLIDA,
      "La entrega no pudo concretarse.",
      EstadoDonacionVista.VENCIDA,
      "Los bienes vencieron antes de poder entregarse.");

  private static final Map<EstadoDonacionVista, String> TEXTO_PENDIENTE = Map.of(
      EstadoDonacionVista.ASIGNACION_REALIZADA,
      "Se alcanzará cuando la donación se asigne a una entidad beneficiaria.",
      EstadoDonacionVista.LISTA_PARA_ENTREGAR,
      "Se alcanzará cuando la donación se incluya en una ruta de reparto.",
      EstadoDonacionVista.EN_TRASLADO,
      "Se alcanzará cuando el camión inicie el recorrido.",
      EstadoDonacionVista.ENTREGADA,
      "Se alcanzará cuando confirmes que recibiste la donación.");

  private final DonacionesApiService donacionesApiService;

  // El backend devuelve sólo las donaciones de la entidad autenticada:
  // si el id no está en la lista, o no existe o no es suya.
  public Optional<DetalleDonacionEntidadVista> detalle(UUID idDonacion) {
    return donacionesApiService.obtenerMisDonacionesAsignadas().stream()
        .filter(donacion -> idDonacion.equals(donacion.idDonacion()))
        .findFirst()
        .map(this::armarDetalle);
  }

  private DetalleDonacionEntidadVista armarDetalle(DonacionAsignadaDTO donacion) {
    EstadoDonacionVista estado = donacion.estadoVista();
    List<HistorialEstadoDTO> historial = donacion.historialEstados() != null
        ? donacion.historialEstados()
        : List.of();

    OffsetDateTime asignada = historial.stream()
        .filter(cambio -> EstadoDonacionVista.ASIGNACION_REALIZADA.name()
            .equals(cambio.getEstadoCambiado()))
        .map(HistorialEstadoDTO::getFechaCambio)
        .filter(Objects::nonNull)
        .reduce((primera, ultima) -> ultima)
        .orElse(null);

    return new DetalleDonacionEntidadVista(
        titulo(donacion),
        estado != null ? estado.getTexto() : donacion.estado(),
        estado != null ? estado.getClaseCss() : null,
        donacion.descripcionBien(),
        donacion.categoria(),
        donacion.subcategoria(),
        donacion.cantidad(),
        donacion.pesoTotalKg() != null ? Medidas.formatear(donacion.pesoTotalKg()) + " kg" : null,
        donacion.volumenTotalM3() != null ? Medidas.formatear(donacion.volumenTotalM3()) + " m³" : null,
        donacion.direccionEntidad(),
        formatear(asignada, FECHA),
        asignada != null ? asignada.toString() : null,
        donacion.tieneEstado(EstadoDonacionVista.EN_TRASLADO.name()),
        donacion.tieneEstado(EstadoDonacionVista.ENTREGADA.name()),
        pasos(estado, historial));
  }

  private static String titulo(DonacionAsignadaDTO donacion) {
    if (donacion.descripcionBien() != null && !donacion.descripcionBien().isBlank()) {
      return donacion.descripcionBien();
    }
    return donacion.subcategoria() != null ? donacion.subcategoria() : "Donación";
  }

  private record Hito(EstadoDonacionVista estado, OffsetDateTime fecha, String motivo) {
  }

  // Lo que ya pasó sale del historial; lo que falta, del recorrido normal de una donación.
  private List<PasoTrazabilidadVista> pasos(EstadoDonacionVista actual,
                                            List<HistorialEstadoDTO> historial) {
    List<Hito> hitos = new ArrayList<>();
    for (HistorialEstadoDTO cambio : historial) {
      EstadoDonacionVista estado = estadoDe(cambio.getEstadoCambiado());
      if (estado != null) {
        hitos.add(new Hito(estado, cambio.getFechaCambio(), cambio.getMotivo()));
      }
    }
    // El historial arranca en el primer cambio: el ingreso al depósito no figura.
    if (hitos.isEmpty() || hitos.get(0).estado() != EstadoDonacionVista.EN_DEPOSITO) {
      hitos.add(0, new Hito(EstadoDonacionVista.EN_DEPOSITO, null, null));
    }
    if (actual != null && hitos.get(hitos.size() - 1).estado() != actual) {
      hitos.add(new Hito(actual, null, null));
    }

    List<PasoTrazabilidadVista> pasos = new ArrayList<>();
    for (int i = 0; i < hitos.size(); i++) {
      boolean esActual = i == hitos.size() - 1 && actual != EstadoDonacionVista.ENTREGADA;
      pasos.add(alcanzado(hitos.get(i), esActual ? "actual" : "cumplido"));
    }

    int posicion = actual != null ? RECORRIDO.indexOf(actual) : -1;
    if (posicion >= 0) {
      RECORRIDO.subList(posicion + 1, RECORRIDO.size()).forEach(estado -> pasos.add(
          new PasoTrazabilidadVista(estado.getTexto(), TEXTO_PENDIENTE.get(estado),
              null, null, null, "bloqueado")));
    }
    return pasos;
  }

  private static PasoTrazabilidadVista alcanzado(Hito hito, String modificador) {
    return new PasoTrazabilidadVista(
        hito.estado().getTexto(),
        TEXTO_ALCANZADO.get(hito.estado()),
        formatear(hito.fecha(), FECHA_HORA),
        hito.fecha() != null ? hito.fecha().toString() : null,
        hito.motivo() != null && !hito.motivo().isBlank() ? hito.motivo() : null,
        modificador);
  }

  private static EstadoDonacionVista estadoDe(String nombre) {
    return Arrays.stream(EstadoDonacionVista.values())
        .filter(estado -> estado.name().equals(nombre))
        .findFirst()
        .orElse(null);
  }

  private static String formatear(OffsetDateTime fecha, DateTimeFormatter formato) {
    return fecha != null
        ? fecha.atZoneSameInstant(ZoneId.systemDefault()).format(formato)
        : null;
  }
}
