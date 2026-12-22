package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.incentivos.EntradaRankingDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionResultanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.HistorialEstadoDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.RankingMensualDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.panel.MetricaInfoVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.panel.TopDonanteVista;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.api.IncentivosApiService;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PanelGeneralAdminService {

    private static final int CANTIDAD_TOP_DONANTES = 3;

    private final DonacionesApiService donacionesApiService;
    private final LogisticaApiService logisticaApiService;
    private final IncentivosApiService incentivosApiService;
    private final RankingAdminService rankingAdminService;

    public List<TopDonanteVista> topDonantes() {
        Optional<RankingMensualDTO> ranking = incentivosApiService.obtenerUltimoRanking();
        if (ranking.isEmpty() || ranking.get().getEntradas() == null) {
            return List.of();
        }

        List<EntradaRankingDTO> podio = ranking.get().getEntradas().stream()
                .sorted(Comparator.comparingInt(EntradaRankingDTO::getPosicion))
                .limit(CANTIDAD_TOP_DONANTES)
                .toList();
        Map<UUID, String> nombrePorDonante = rankingAdminService.nombresPorDonante(podio.stream()
                .map(EntradaRankingDTO::getDonanteId)
                .toList());

        return podio.stream()
                .map(entrada -> new TopDonanteVista(
                        nombrePorDonante.getOrDefault(entrada.getDonanteId(), "Donante sin nombre"),
                        rankingAdminService.misiones(entrada.getCantidadMisionesCumplidas())))
                .toList();
    }

    public List<MetricaInfoVista> metricas() {
        List<DonacionDTO> donaciones = donacionesApiService.obtenerDonaciones();
        List<CamionDTO> camiones = logisticaApiService.obtenerCamiones();
        LocalDate hoy = LocalDate.now();

        return List.of(
                metricaDeEstado("Donaciones en depósito", EstadoDonacionVista.EN_DEPOSITO, donaciones, hoy),
                metricaDeEstado("Donaciones asignadas", EstadoDonacionVista.ASIGNACION_REALIZADA, donaciones, hoy),
                metricaDeCamiones(camiones));
    }

    // El estado vive en cada resultante, no en la donación: se cuentan resultantes
    private MetricaInfoVista metricaDeEstado(String texto, EstadoDonacionVista estado,
                                             List<DonacionDTO> donaciones, LocalDate hoy) {
        String codigo = estado.name();
        int cantidadHoy = 0;
        int cantidadAyer = 0;

        for (DonacionDTO donacion : donaciones) {
            for (DonacionResultanteDTO resultante : donacion.getDonacionesResultantes()) {
                if (codigo.equals(resultante.getEstado())) {
                    cantidadHoy++;
                }
                if (estadoAlCierreDeAyer(donacion, resultante, hoy).filter(codigo::equals).isPresent()) {
                    cantidadAyer++;
                }
            }
        }

        int diferencia = cantidadHoy - cantidadAyer;
        if (diferencia > 0) {
            return new MetricaInfoVista(texto, cantidadHoy, diferencia + " más que ayer",
                    "metrica_comparacion_sube");
        }
        if (diferencia < 0) {
            return new MetricaInfoVista(texto, cantidadHoy, -diferencia + " menos que ayer",
                    "metrica_comparacion_baja");
        }
        return new MetricaInfoVista(texto, cantidadHoy, "Igual que ayer", null);
    }

    // Reconstruye el estado con el historial: el último cambio antes de hoy manda.
    // El estado inicial (EN_DEPOSITO) no queda en el historial, así que sin cambios previos es ese.
    private Optional<String> estadoAlCierreDeAyer(DonacionDTO donacion, DonacionResultanteDTO resultante,
                                                  LocalDate hoy) {
        if (donacion.getFechaDonacion() != null && !donacion.getFechaDonacion().isBefore(hoy)) {
            return Optional.empty();
        }

        Instant inicioDeHoy = hoy.atStartOfDay(ZoneId.systemDefault()).toInstant();
        List<HistorialEstadoDTO> historial =
                Objects.requireNonNullElse(resultante.getHistorialEstados(), List.of());

        String estado = historial.stream()
                .filter(cambio -> cambio.getFechaCambio() != null
                        && cambio.getFechaCambio().toInstant().isBefore(inicioDeHoy))
                .reduce((anterior, siguiente) -> siguiente)
                .map(HistorialEstadoDTO::getEstadoCambiado)
                .orElse(EstadoDonacionVista.EN_DEPOSITO.name());
        return Optional.of(estado);
    }

    // Logística no guarda fechas de los camiones, así que no hay comparativa contra ayer
    private MetricaInfoVista metricaDeCamiones(List<CamionDTO> camiones) {
        long activos = camiones.stream()
                .filter(camion -> Boolean.TRUE.equals(camion.getActivo()))
                .count();
        long inactivos = camiones.size() - activos;

        String detalle = inactivos == 1 ? "1 inactivo" : inactivos + " inactivos";
        return new MetricaInfoVista("Camiones activos", Math.toIntExact(activos), detalle, null);
    }
}
