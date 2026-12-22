package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.requests.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.requests.EntidadPerfilRequest;
import ar.edu.utn.frba.dds.donaciones.services.EntidadBeneficiariaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/entidades")
@PreAuthorize("hasRole('ADMIN')")


public class EntidadController {

    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public EntidadController(EntidadBeneficiariaService entidadBeneficiariaService) {
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'ENTIDAD')")
    public ResponseEntity<?> obtenerEntidades(){
        List<EntidadBeneficiaria> entidadesBeneficiarias = entidadBeneficiariaService.obtenerEntidades();
        return ResponseEntity.ok(Map.of("status", "success", "data", entidadesBeneficiarias));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'ENTIDAD')")
    public ResponseEntity<?> buscarEntidadPorId(@PathVariable UUID id){
        EntidadBeneficiaria entidad = entidadBeneficiariaService.obtenerEntidad(id);
        return ResponseEntity.ok(Map.of("status", "success", "data", entidad));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or (hasRole('ENTIDAD') and authentication.details == null)")
    public ResponseEntity<?> crearEntidad(@Valid @RequestBody EntidadBeneficiariaRequest entidad){
        EntidadBeneficiaria entidadCreada = entidadBeneficiariaService.crearEntidad(entidad);
        return ResponseEntity.status(201).body(Map.of("status", "success", "data", entidadCreada));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('ENTIDAD') and #id.toString() == authentication.details)")
    public ResponseEntity<?> actualizarPerfil(@PathVariable UUID id, @RequestBody EntidadPerfilRequest request){
        EntidadBeneficiaria entidad = entidadBeneficiariaService.actualizarPerfil(id, request);
        return ResponseEntity.ok(Map.of("status", "success", "data", entidad));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarEntidad(@PathVariable UUID id){
        entidadBeneficiariaService.eliminarEntidad(id);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Entidad eliminada"));
    }


}
