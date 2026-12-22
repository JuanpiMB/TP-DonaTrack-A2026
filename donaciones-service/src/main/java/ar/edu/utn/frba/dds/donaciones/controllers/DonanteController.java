package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.dto.DonanteResumenDTO;
import ar.edu.utn.frba.dds.donaciones.dto.PaginaDTO;
import ar.edu.utn.frba.dds.donaciones.requests.DonantePerfilRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import ar.edu.utn.frba.dds.donaciones.services.DonanteService;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donantes")
@PreAuthorize("hasRole('ADMIN')")
public class DonanteController {

  private final DonanteService donanteService;
  private final DonacionService donacionService;

  public DonanteController(DonanteService donanteService, DonacionService donacionService) {
    this.donanteService = donanteService;
    this.donacionService = donacionService;
  }

  @GetMapping
  public ResponseEntity<?> obtenerDonantes(@RequestParam(required = false) String buscar,
                                           @RequestParam(required = false) List<UUID> ids,
                                           @RequestParam(defaultValue = "0") int pagina,
                                           @RequestParam(defaultValue = "20") int tamanio) {
    PaginaDTO<DonanteResumenDTO> donantes = donanteService.buscarDonantes(buscar, ids, pagina, tamanio);
    return ResponseEntity.ok(Map.of("status", "success", "data", donantes));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') "
      + "or (hasRole('DONANTE') and #id.toString() == authentication.details)")
  public ResponseEntity<?> obtenerDonante(@PathVariable UUID id) {
    Donante donante = donanteService.obtenerDonantePorId(id);
    return ResponseEntity.ok(Map.of("status", "success", "data", donante));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or (hasRole('DONANTE') and authentication.details == null)")
  public ResponseEntity<?> crearDonante(@Valid @RequestBody DonanteRequest request) {
    Donante donanteCreado = donanteService.crearDonante(request);

    return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "status", "success",
            "data", donanteCreado
    ));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') "
      + "or (hasRole('DONANTE') and #id.toString() == authentication.details)")
  public ResponseEntity<?> actualizarPerfil(@PathVariable UUID id,
                                            @RequestBody DonantePerfilRequest request) {
    Donante donante = donanteService.actualizarPerfil(id, request);
    return ResponseEntity.ok(Map.of("status", "success", "data", donante));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> eliminarDonante(@PathVariable UUID id){
    Donante donanteEliminado = donanteService.eliminarDonante(id);

    return ResponseEntity.ok(Map.of(
            "status", "success",
            "data", donanteEliminado
    ));
  }

  @GetMapping ("/{idDonante}/donaciones")
  @PreAuthorize("hasAnyRole('ADMIN','DONANTE')")
  public ResponseEntity<?> obtenerDonacionesDeDonante(@PathVariable UUID idDonante,
                                                      Authentication autenticacion){
    boolean esAdmin = autenticacion.getAuthorities().stream()
        .anyMatch(autoridad->autoridad.getAuthority().equals("ROLE_ADMIN"));
    if(!esAdmin){
      donacionService.validarQueDonacionSeaSuyo(idDonante, autenticacion.getName());
    }
    return ResponseEntity.ok(Map.of("status", "success", "data",
        donacionService.obtenerDonacionesDeDonante(idDonante)));
  }
}
