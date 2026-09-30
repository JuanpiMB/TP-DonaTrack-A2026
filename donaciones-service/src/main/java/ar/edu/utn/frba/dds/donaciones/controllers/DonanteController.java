package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonanteService;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donantes")
@PreAuthorize("hasRole('ADMIN')")
public class DonanteController {

  private final DonanteService donanteService;

  public DonanteController(DonanteService donanteService) {
    this.donanteService = donanteService;
  }

  @GetMapping
  public ResponseEntity<?> obtenerDonantes() {
    List<Donante> donantes = donanteService.obtenerDonantes();
    return ResponseEntity.ok(Map.of("status", "success", "data", donantes));
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
  public ResponseEntity<?> crearDonante(@Valid @RequestBody DonanteRequest request) {
    Donante donanteCreado = donanteService.crearDonante(request);

    return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "status", "success",
            "data", donanteCreado
    ));
  }

  /*@PatchMapping
  public ResponseEntity<?> modificarDonacion(@Valid @RequestBody DonanteRequest request, @PathVariable UUID id){
    Donante donanteModificado = donanteService.modificarDonante(request, id);
    return ResponseEntity.status(HttpStatus.OK).body(Map.of(
            "status", "success",
            "data", donanteModificado
    ));
  }*/

  @DeleteMapping("/{id}")
  public ResponseEntity<?> eliminarDonante(@PathVariable UUID id){
    Donante donanteEliminado = donanteService.eliminarDonante(id);

    return ResponseEntity.ok(Map.of(
            "status", "success",
            "data", donanteEliminado
    ));
  }


}
