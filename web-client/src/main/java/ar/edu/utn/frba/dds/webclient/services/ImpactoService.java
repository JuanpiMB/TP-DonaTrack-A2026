package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.DestacadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.ImpactoDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class ImpactoService {

  private static final int DIAS = 30;
  private static final int DESTACADAS = 3;

  public ImpactoDTO resumir(List<EntregaRecibidaDTO> entregas, boolean conError) {
    LocalDateTime desde = LocalDate.now().minusDays(DIAS - 1).atStartOfDay();
    List<EntregaRecibidaDTO> delPeriodo = entregas.stream()
        .filter(entrega -> entrega.getFechaRecepcion() != null
            && !entrega.getFechaRecepcion().isBefore(desde))
        .sorted(Comparator.comparing(EntregaRecibidaDTO::getFechaRecepcion).reversed())
        .toList();

    long bienes = delPeriodo.stream()
        .flatMap(entrega -> bienesDe(entrega).stream())
        .map(EntregaRecibidaDTO.Bien::getCantidad)
        .filter(Objects::nonNull)
        .mapToLong(Integer::longValue)
        .sum();

    long entidades = delPeriodo.stream()
        .map(EntregaRecibidaDTO::getEntidad)
        .filter(Objects::nonNull)
        .map(EntregaRecibidaDTO.Entidad::getIdEntidad)
        .filter(Objects::nonNull)
        .distinct()
        .count();

    long conFoto = delPeriodo.stream().filter(this::tieneFoto).count();
    Integer porcentaje = delPeriodo.isEmpty()
        ? null
        : (int) Math.round(conFoto * 100.0 / delPeriodo.size());

    List<DestacadaDTO> destacadas = delPeriodo.stream()
        .filter(this::tieneFoto)
        .limit(DESTACADAS)
        .map(this::destacada)
        .toList();

    return new ImpactoDTO(bienes, entidades, porcentaje, delPeriodo.size(), destacadas, conError);
  }

  private boolean tieneFoto(EntregaRecibidaDTO entrega) {
    return entrega.getFotos() != null && !entrega.getFotos().isEmpty();
  }

  private List<EntregaRecibidaDTO.Bien> bienesDe(EntregaRecibidaDTO entrega) {
    return entrega.getBienes() != null ? entrega.getBienes() : List.of();
  }

  private DestacadaDTO destacada(EntregaRecibidaDTO entrega) {
    String entidad = entrega.getEntidad() != null ? entrega.getEntidad().getRazonSocial() : null;
    return new DestacadaDTO(entrega.getFotos().get(0), titulo(entrega), entidad,
        entrega.getFechaRecepcion());
  }

  private String titulo(EntregaRecibidaDTO entrega) {
    List<EntregaRecibidaDTO.Bien> bienes = bienesDe(entrega);
    if (bienes.isEmpty()) {
      return "Donación entregada";
    }
    EntregaRecibidaDTO.Bien primero = bienes.get(0);
    String descripcion = Objects.requireNonNullElse(primero.getDescripcion(), "Donación");
    String titulo = primero.getCantidad() != null
        ? primero.getCantidad() + " · " + descripcion
        : descripcion;
    return bienes.size() > 1 ? titulo + " y " + (bienes.size() - 1) + " más" : titulo;
  }
}
