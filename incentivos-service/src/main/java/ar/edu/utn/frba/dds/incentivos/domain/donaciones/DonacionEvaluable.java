package ar.edu.utn.frba.dds.incentivos.domain.donaciones;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Lo que las misiones necesitan saber de una donación, independiente del
 * formato del mensaje que la trajo (evento de registro o de entrega).
 */
public record DonacionEvaluable(
        UUID donanteId,
        LocalDate fecha,
        List<ItemEvaluable> items,
        boolean entregada
) {

  public DonacionEvaluable {
    fecha = fecha != null ? fecha : LocalDate.now();
    items = items != null ? List.copyOf(items) : List.of();
  }

  public int cantidadTotalDeBienes() {
    return items.stream()
            .mapToInt(ItemEvaluable::cantidad)
            .sum();
  }

  public Set<String> categorias() {
    return items.stream()
            .map(ItemEvaluable::categoria)
            .filter(categoria -> categoria != null && !categoria.isBlank())
            .collect(Collectors.toSet());
  }

  public YearMonth mes() {
    return YearMonth.from(fecha);
  }
}
