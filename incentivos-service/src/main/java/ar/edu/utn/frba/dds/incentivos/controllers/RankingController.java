package ar.edu.utn.frba.dds.incentivos.controllers;

import ar.edu.utn.frba.dds.incentivos.domain.rankings.RankingMensual;
import ar.edu.utn.frba.dds.incentivos.responses.RankingMensualResponse;
import ar.edu.utn.frba.dds.incentivos.services.RankingService;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/incentivos/rankings")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RankingController {

  private final RankingService rankingService;

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
  public ResponseEntity<?> obtenerHistorial() {

    List<RankingMensualResponse> data = rankingService.historial()
        .stream()
        .map(RankingMensualResponse::from)
        .toList();

    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", data
    ));
  }

  @GetMapping("/ultimo")
  @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
  public ResponseEntity<?> obtenerUltimo() {

    RankingMensual ranking = rankingService.ultimo()
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Todavía no se generó ningún ranking mensual"
        ));

    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", RankingMensualResponse.from(ranking)
    ));
  }

  @GetMapping("/{anio}/{mes}")
  @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
  public ResponseEntity<?> obtenerPorPeriodo(
          @PathVariable int anio,
          @PathVariable int mes
  ) {

    validarPeriodo(mes, anio);

    RankingMensual ranking = rankingService.obtenerRanking(mes, anio)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "No hay un ranking generado para " + mes + "/" + anio
        ));

    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", RankingMensualResponse.from(ranking)
    ));
  }

  @PostMapping("/{anio}/{mes}")
  public ResponseEntity<?> generar(
          @PathVariable int anio,
          @PathVariable int mes
  ) {

    validarPeriodo(mes, anio);

    RankingMensual ranking = rankingService.generarRanking(
            YearMonth.of(anio, mes)
    );

    return ResponseEntity.ok(Map.of(
        "status", "success",
        "data", RankingMensualResponse.from(ranking)
    ));
  }

  private void validarPeriodo(int mes, int anio) {

    if (mes < 1 || mes > 12) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "El mes debe estar entre 1 y 12"
      );
    }

    if (anio <= 0) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "El año debe ser mayor a cero"
      );
    }
  }
}
