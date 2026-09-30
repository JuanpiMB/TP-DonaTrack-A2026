package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;
import ar.edu.utn.frba.dds.donaciones.requests.RepresentanteRequest;
import ar.edu.utn.frba.dds.donaciones.services.NecesidadService;
import ar.edu.utn.frba.dds.donaciones.services.RepresentanteService;
import jakarta.validation.Valid;
import java.util.Map;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/entidades/{idEntidad}/representantes")
@PreAuthorize("hasRole('ADMIN')")
public class RepresentanteController {
    private final RepresentanteService representanteService;

    public RepresentanteController(RepresentanteService representanteService){
        this.representanteService = representanteService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTIDAD')")
    public ResponseEntity<?> obtenerRepresentantes(@PathVariable UUID idEntidad){
        List<Representante> representantes = representanteService.obtenerRepresentantes(idEntidad);
        return ResponseEntity.ok(Map.of("status", "success", "data", representantes));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTIDAD')")
    public ResponseEntity<?> añadirRepresentante(
            @PathVariable UUID idEntidad,
            @Valid @RequestBody RepresentanteRequest request) {

        Representante representanteAñadido = representanteService.añadirRepresentante(idEntidad, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "success", "data", representanteAñadido));
    }

    @PatchMapping("/{idRepresentante}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTIDAD')")
    public ResponseEntity<?> modificarRepresentante(
            @PathVariable UUID idEntidad,
            @PathVariable UUID idRepresentante,
            @Valid @RequestBody RepresentanteRequest request){
        Representante representanteModificado = representanteService.modificarRepresentante(idEntidad, idRepresentante, request);
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("status", "success", "data", representanteModificado));
    }

    @DeleteMapping("/{idRepresentante}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTIDAD')")
    public ResponseEntity<?> eliminarRepresentante(
            @PathVariable UUID idEntidad,
            @PathVariable UUID idRepresentante) {

        Representante representanteEliminado = representanteService.eliminarRepresentante(idEntidad, idRepresentante);
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("status", "success", "data", representanteEliminado));
    }

}
