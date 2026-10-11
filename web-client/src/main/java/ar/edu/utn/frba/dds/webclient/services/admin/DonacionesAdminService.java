package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienADonarDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CambioEstadoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionPendienteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionResultanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.EntidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadPuntuadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.PropuestaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.CandidataVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.TarjetaDonacionVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonacionesAdminService {

    // Cambios de estado que hace el admin a mano. El resto los hacen la propuesta o logística.
    private static final Map<String, List<String>> ESTADOS_MANUALES = Map.of(
            "EN_DEPOSITO", List.of("VENCIDA"),
            "ENTREGA_FALLIDA", List.of("EN_DEPOSITO"));

    // El backend rechaza estos estados si no viene una justificación
    private static final Set<String> ESTADOS_CON_MOTIVO = Set.of("VENCIDA", "ENTREGA_FALLIDA");

    private static final int MAXIMO_CANDIDATAS = 10;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DonacionesApiService donacionesApiService;

    public List<TarjetaDonacionVista> tarjetas() {
        List<DonacionDTO> donaciones = donacionesApiService.obtenerDonaciones();
        List<PropuestaDTO> propuestas = donacionesApiService.obtenerPropuestas();
        List<EntidadDTO> entidades = donacionesApiService.obtenerEntidades();

        Map<UUID, PropuestaDTO> propuestaPorResultante = propuestas.stream()
                .collect(Collectors.toMap(
                        PropuestaDTO::getIdDonacionResultante,
                        propuesta -> propuesta,
                        (una, otra) -> una));

        Map<UUID, String> nombreEntidad = entidades.stream()
                .filter(entidad -> entidad.getRazonSocial() != null)
                .collect(Collectors.toMap(EntidadDTO::getId, EntidadDTO::getRazonSocial));

        List<TarjetaDonacionVista> tarjetas = new ArrayList<>();
        for (DonacionDTO donacion : donaciones) {
            for (DonacionResultanteDTO resultante : donacion.getDonacionesResultantes()) {
                PropuestaDTO propuesta = propuestaPorResultante.get(resultante.getId());
                tarjetas.add(armarTarjeta(donacion, resultante, propuesta, nombreEntidad));
            }
        }
        return tarjetas;
    }

    // Las que cargaron los donantes y todavía no llegaron al depósito
    public List<DonacionPendienteDTO> pendientes() {
        return donacionesApiService.obtenerDonacionesPendientes();
    }

    public void aceptarPendiente(UUID idPendiente) {
        donacionesApiService.aceptarDonacionPendiente(idPendiente);
    }

    public void rechazarPendiente(UUID idPendiente) {
        donacionesApiService.rechazarDonacionPendiente(idPendiente);
    }

    public void asignarEntidad(UUID idPropuesta, UUID idEntidad) {
        if (idEntidad == null) {
            throw new ValidacionException(Map.of("idEntidad", "Elegí una entidad beneficiaria"));
        }
        donacionesApiService.asignarEntidad(idPropuesta, idEntidad);
    }

    public void cambiarEstado(UUID idResultante, String estado, String motivo) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (estado == null || estado.isBlank()) {
            errores.put("estado", "Elegí el nuevo estado");
        } else if (ESTADOS_CON_MOTIVO.contains(estado) && (motivo == null || motivo.isBlank())) {
            errores.put("motivo", "Contá por qué la donación pasa a ese estado");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        String motivoLimpio = motivo == null || motivo.isBlank() ? null : motivo.trim();
        donacionesApiService.cambiarEstado(idResultante, new CambioEstadoDTO(estado, motivoLimpio));
    }

    private TarjetaDonacionVista armarTarjeta(DonacionDTO donacion, DonacionResultanteDTO resultante,
                                              PropuestaDTO propuesta, Map<UUID, String> nombreEntidad) {
        BienADonarDTO bienADonar = resultante.getBienADonar();
        EstadoDonacionVista estado = EstadoDonacionVista.valueOf(resultante.getEstado());

        TarjetaDonacionVista tarjeta = new TarjetaDonacionVista();
        tarjeta.setIdResultante(resultante.getId());
        tarjeta.setCodigo("#" + resultante.getId().toString().substring(0, 8).toUpperCase());
        tarjeta.setBien(bienADonar.getBien().getDescripcion());
        tarjeta.setDonante(nombreDonante(donacion.getDonanteAsociado()));
        tarjeta.setCantidad(cantidad(bienADonar, resultante.getEsUsado()));
        tarjeta.setVencimiento(bienADonar.getFechaDeVencimiento() != null
                ? bienADonar.getFechaDeVencimiento().format(FORMATO_FECHA)
                : null);
        tarjeta.setEstado(resultante.getEstado());
        tarjeta.setEstadoTexto(estado.getTexto());
        tarjeta.setEstadoClase(estado.getClaseCss());
        tarjeta.setEstados(ESTADOS_MANUALES.getOrDefault(resultante.getEstado(), List.of()).stream()
                .map(EstadoDonacionVista::valueOf)
                .toList());

        if (propuesta == null) {
            tarjeta.setCandidatas(List.of());
        } else {
            tarjeta.setIdPropuesta(propuesta.getIdPropuesta());
            tarjeta.setCandidatas(candidatas(propuesta, nombreEntidad));
            tarjeta.setEntidad(propuesta.getRazonSocialEntidadFinal());
        }
        return tarjeta;
    }

    private List<CandidataVista> candidatas(PropuestaDTO propuesta, Map<UUID, String> nombreEntidad) {
        if (propuesta.getPosiblesRankings() == null) {
            return List.of();
        }

        Map<UUID, Double> mejorScorePorEntidad = propuesta.getPosiblesRankings().stream()
                .filter(ranking -> ranking.getNecesidades() != null)
                .flatMap(ranking -> ranking.getNecesidades().stream())
                .filter(necesidad -> necesidad.getIdEntidad() != null)
                .collect(Collectors.toMap(
                        NecesidadPuntuadaDTO::getIdEntidad,
                        NecesidadPuntuadaDTO::getScore,
                        Math::max));

        return mejorScorePorEntidad.entrySet().stream()
                .map(entrada -> new CandidataVista(
                        entrada.getKey(),
                        nombreEntidad.getOrDefault(entrada.getKey(), "Entidad sin nombre"),
                        entrada.getValue()))
                .sorted(Comparator.comparingDouble(CandidataVista::getScore).reversed())
                .limit(MAXIMO_CANDIDATAS)
                .toList();
    }

    private String nombreDonante(DonanteDTO donante) {
        if (donante == null) {
            return "Sin donante";
        }
        return Objects.requireNonNullElse(donante.getRazonSocial(),
                Objects.requireNonNullElse(donante.getNombre(), "Sin nombre"));
    }

    private String cantidad(BienADonarDTO bienADonar, Boolean esUsado) {
        String unidad = Objects.requireNonNullElse(bienADonar.getBien().getUnidad(), "unidades");
        String texto = bienADonar.getCantidad() + " " + unidad;
        return Boolean.TRUE.equals(esUsado) ? texto + " (usadas)" : texto;
    }
}
