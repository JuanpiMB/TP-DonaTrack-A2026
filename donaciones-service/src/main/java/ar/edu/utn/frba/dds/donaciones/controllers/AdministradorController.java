package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.dto.EstadoImportacionDTO;
import ar.edu.utn.frba.dds.donaciones.dto.PropuestaAsignacionDTO;
import ar.edu.utn.frba.dds.donaciones.dto.ResultadoImportacionDonantes;
import ar.edu.utn.frba.dds.donaciones.requests.AsignacionResultado;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonanteService;
import ar.edu.utn.frba.dds.donaciones.services.ImportacionDonantesService;
import ar.edu.utn.frba.dds.donaciones.services.MatchmakingService;
import ar.edu.utn.frba.dds.donaciones.services.PropuestaService;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/administrador")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdministradorController {
    @NonNull
    private final PropuestaService propuestaService;

    @NonNull
    private final ImportacionDonantesService importacionDonantesService;

    @NonNull
    private final DonanteService donanteService;

    @NonNull
    private final MatchmakingService matchmakingService;

    @PostMapping("/donantes")
    public ResponseEntity<?> registrarDonante(@Valid @RequestBody DonanteRequest request) {
        Donante donante = donanteService.crearDonanteConCuenta(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "status", "success",
                "data", donante
        ));
    }

    @PostMapping("/donantes/importar")
    public ResponseEntity<?> importarDonantes(@RequestParam("archivo") MultipartFile archivo,
                                              @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacion) {
        EstadoImportacionDTO importacion = importacionDonantesService.importar(archivo, autorizacion);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "status", "success",
                "data", importacion
        ));
    }

    @GetMapping("/donantes/importaciones/actual")
    public ResponseEntity<?> importacionActual() {
        return importacionDonantesService.importacionActual()
                .<ResponseEntity<?>>map(importacion -> ResponseEntity.ok(Map.of(
                        "status", "success",
                        "data", importacion
                )))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/donantes/cuentas-pendientes")
    public ResponseEntity<?> contarCuentasPendientes() {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", Map.of("pendientes", importacionDonantesService.cuentasPendientes())
        ));
    }

    @PostMapping("/donantes/cuentas-pendientes")
    public ResponseEntity<?> crearCuentasPendientes() {
        ResultadoImportacionDonantes resultado = importacionDonantesService.crearCuentasPendientes();
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", resultado
        ));
    }

    // A demanda: además de lo que el job hace cada minuto, rehace las propuestas sin resolver
    @PostMapping("/matchmaking")
    public ResponseEntity<?> ejecutarMatchmaking() {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", matchmakingService.recalcular()
        ));
    }

    @GetMapping("/propuestas")
    public ResponseEntity<?> obtenerPropuestas() {
        List<PropuestaAsignacionDTO> propuestas = propuestaService.obtenerPropuestas();
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", propuestas
        ));
    }

    @PostMapping("/propuestas")
    public ResponseEntity<?> seleccionarEntidad(@RequestParam UUID idPropuesta, @RequestParam UUID idEntidad) {
        AsignacionResultado resultado = propuestaService.asignarEntidad(idPropuesta, idEntidad);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", resultado
        ));
    }
}
