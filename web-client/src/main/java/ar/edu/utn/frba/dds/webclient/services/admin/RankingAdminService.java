package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.incentivos.EntradaRankingDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonanteResumenDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.RankingMensualDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.ranking.EntradaRankingVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.ranking.PeriodoRankingVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.ranking.RankingVista;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.api.IncentivosApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RankingAdminService {

    private static final int CANTIDAD_BARRAS = 5;
    private static final Locale ESPANOL = Locale.forLanguageTag("es");

    private final IncentivosApiService incentivosApiService;
    private final DonacionesApiService donacionesApiService;

    public RankingVista ranking(Integer anio, Integer mes) {
        List<RankingMensualDTO> historial = incentivosApiService.obtenerHistorialDeRankings().stream()
                .sorted(Comparator.comparingInt(RankingMensualDTO::getAnio)
                        .thenComparingInt(RankingMensualDTO::getMes)
                        .reversed())
                .toList();

        if (historial.isEmpty()) {
            return new RankingVista(List.of(), null, List.of(), List.of());
        }

        RankingMensualDTO elegido = historial.stream()
                .filter(ranking -> Objects.equals(anio, ranking.getAnio())
                        && Objects.equals(mes, ranking.getMes()))
                .findFirst()
                .orElse(historial.get(0));

        List<PeriodoRankingVista> periodos = historial.stream()
                .map(ranking -> new PeriodoRankingVista(ranking.getAnio(), ranking.getMes(),
                        nombrePeriodo(ranking), ranking == elegido))
                .toList();

        List<EntradaRankingVista> entradas = entradas(elegido);
        return new RankingVista(periodos, nombrePeriodo(elegido), entradas,
                entradas.stream().limit(CANTIDAD_BARRAS).toList());
    }

    public RankingMensualDTO generar(int anio, int mes){
        return incentivosApiService.generarRanking(anio, mes);
    }

    public Map<UUID, String> nombresPorDonante(Collection<UUID> ids) {
        return donacionesApiService.obtenerDonantesPorIds(ids).stream()
                .collect(Collectors.toMap(DonanteResumenDTO::getId, this::nombreDonante, (uno, otro) -> uno));
    }

    public String misiones(int cantidad) {
        return cantidad == 1 ? "1 misión cumplida" : cantidad + " misiones cumplidas";
    }

    private List<EntradaRankingVista> entradas(RankingMensualDTO ranking) {
        if (ranking.getEntradas() == null || ranking.getEntradas().isEmpty()) {
            return List.of();
        }

        Map<UUID, String> nombres = nombresPorDonante(ranking.getEntradas().stream()
                .map(EntradaRankingDTO::getDonanteId)
                .toList());
        int maximo = ranking.getEntradas().stream()
                .mapToInt(EntradaRankingDTO::getCantidadMisionesCumplidas)
                .max()
                .orElse(0);

        return ranking.getEntradas().stream()
                .sorted(Comparator.comparingInt(EntradaRankingDTO::getPosicion))
                .map(entrada -> new EntradaRankingVista(
                        entrada.getPosicion(),
                        nombres.getOrDefault(entrada.getDonanteId(), "Donante sin nombre"),
                        misiones(entrada.getCantidadMisionesCumplidas()),
                        maximo == 0 ? 0 : entrada.getCantidadMisionesCumplidas() * 100 / maximo,
                        entrada.isDestacado()))
                .toList();
    }

    private String nombrePeriodo(RankingMensualDTO ranking) {
        String mes = Month.of(ranking.getMes()).getDisplayName(TextStyle.FULL, ESPANOL);
        return Character.toUpperCase(mes.charAt(0)) + mes.substring(1) + " " + ranking.getAnio();
    }

    private String nombreDonante(DonanteResumenDTO donante) {
        return Objects.requireNonNullElse(donante.getRazonSocial(),
                Objects.requireNonNullElse(donante.getNombre(), "Donante sin nombre"));
    }
}
