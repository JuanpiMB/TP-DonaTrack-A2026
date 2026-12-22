package ar.edu.utn.frba.dds.incentivos.controllers;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.requests.ConfigurarVisibilidadRequest;
import ar.edu.utn.frba.dds.incentivos.responses.CategoriaResponse;
import ar.edu.utn.frba.dds.incentivos.responses.InsigniaObtenidaResponse;
import ar.edu.utn.frba.dds.incentivos.responses.MetricasDonanteResponse;
import ar.edu.utn.frba.dds.incentivos.responses.MisionCumplidaResponse;
import ar.edu.utn.frba.dds.incentivos.responses.ProgresoMisionResponse;
import ar.edu.utn.frba.dds.incentivos.services.InsigniasService;
import ar.edu.utn.frba.dds.incentivos.services.MetricasService;
import ar.edu.utn.frba.dds.incentivos.services.MisionesService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incentivos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class IncentivosController {

  private final InsigniasService insigniasService;
  private final MisionesService misionesService;
  private final MetricasService metricasService;

  @GetMapping("/donantes/{donanteId}/insignias")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('DONANTE_HUMANO') and #donanteId.toString() == authentication.details)")
  public ResponseEntity<?> obtenerInsignias(@PathVariable UUID donanteId) {
    List<InsigniaObtenida> insignias =
            insigniasService.getInsigniasByDonanteId(donanteId);

    List<InsigniaObtenidaResponse> data = insignias.stream()
            .map(InsigniaObtenidaResponse::from)
            .collect(Collectors.toList());

    return ResponseEntity.ok(
            Map.of("status", "success", "data", data)
    );
  }

  @PatchMapping("/donantes/{donanteId}/insignias/{insigniaId}")
  @PreAuthorize("hasAuthority('DONANTE_HUMANO') and #donanteId.toString() == authentication.details")
  public ResponseEntity<?> configurarVisibilidadDeInsignia(
          @PathVariable UUID donanteId,
          @PathVariable String insigniaId,
          @Valid @RequestBody ConfigurarVisibilidadRequest request
  ) {

    InsigniaObtenida insigniaObtenida =
            insigniasService.configurarVisibilidad(
                    donanteId,
                    insigniaId,
                    request.esVisible()
            );

    return ResponseEntity.ok(Map.of(
            "status", "success",
            "data", InsigniaObtenidaResponse.from(insigniaObtenida)
    ));
  }

  @GetMapping("/donantes/{donanteId}/misiones-completadas")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('DONANTE_HUMANO') and #donanteId.toString() == authentication.details)")
  public ResponseEntity<?> obtenerMisionesCompletadas(
          @PathVariable UUID donanteId
  ) {
    List<MisionCumplida> misiones =
            misionesService.obtenerMisionesCompletadas(donanteId);

    List<MisionCumplidaResponse> data = misiones.stream()
            .map(MisionCumplidaResponse::from)
            .collect(Collectors.toList());

    return ResponseEntity.ok(
            Map.of("status", "success", "data", data)
    );
  }

  @GetMapping("/donantes/{donanteId}/mision-activa")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('DONANTE_HUMANO') and #donanteId.toString() == authentication.details)")
  public ResponseEntity<?> obtenerMisionActiva(
          @PathVariable UUID donanteId
  ) {
    return misionesService.obtenerMisionActiva(donanteId)
            .map(progreso -> ResponseEntity.ok(
                    Map.of(
                            "status",
                            "success",
                            "data",
                            ProgresoMisionResponse.from(progreso)
                    )
            ))
            .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/donantes/{donanteId}/categoria")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('DONANTE_HUMANO') and #donanteId.toString() == authentication.details)")
  public ResponseEntity<?> obtenerCategoria(
          @PathVariable UUID donanteId
  ) {
    Categoria categoria =
            misionesService.obtenerCategoriaActual(donanteId);

    return ResponseEntity.ok(
            Map.of("status", "success", "data", CategoriaResponse.from(categoria))
    );
  }

  @GetMapping("/donantes/{donanteId}/metricas")
  @PreAuthorize("hasRole('ADMIN') or (hasRole('DONANTE') and #donanteId.toString() == authentication.details)")
  public ResponseEntity<?> obtenerMetricas(
          @PathVariable UUID donanteId
  ) {
    MetricasDonante metricas =
            metricasService.calcular(donanteId);

    return ResponseEntity.ok(
            Map.of("status", "success", "data", MetricasDonanteResponse.from(metricas))
    );
  }
}