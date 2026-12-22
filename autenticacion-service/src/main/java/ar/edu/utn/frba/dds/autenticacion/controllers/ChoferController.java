package ar.edu.utn.frba.dds.autenticacion.controllers;

import ar.edu.utn.frba.dds.autenticacion.requests.CambioCamionRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.CuentaChoferRequest;
import ar.edu.utn.frba.dds.autenticacion.responses.ChoferResponse;
import ar.edu.utn.frba.dds.autenticacion.responses.CuentaCreadaResponse;
import ar.edu.utn.frba.dds.autenticacion.services.ChoferService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/admin/choferes")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ChoferController {

  private final ChoferService choferService;

  @PostMapping
  public ResponseEntity<?> crear(@Valid @RequestBody CuentaChoferRequest request) {
    CuentaCreadaResponse cuenta = choferService.crear(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(Map.of("status", "success", "data", cuenta));
  }

  @GetMapping
  public ResponseEntity<?> listar(@RequestParam(required = false) UUID idCamion) {
    List<ChoferResponse> choferes = choferService.listar(idCamion);
    return ResponseEntity.ok(Map.of("status", "success", "data", choferes));
  }

  @PatchMapping("/{idCuenta}")
  public ResponseEntity<Void> cambiarCamion(@PathVariable UUID idCuenta,
                                            @Valid @RequestBody CambioCamionRequest request) {
    choferService.cambiarCamion(idCuenta, request.getIdCamion());
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{idCuenta}")
  public ResponseEntity<Void> borrar(@PathVariable UUID idCuenta) {
    choferService.borrar(idCuenta);
    return ResponseEntity.noContent().build();
  }
}
