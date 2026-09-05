package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.requests.AsignacionResultado;
import ar.edu.utn.frba.dds.donaciones.services.PropuestaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/administrador")
public class AdministradorController {
    private final PropuestaService propuestaService;

    public AdministradorController(PropuestaService propuestaService){
        this.propuestaService = propuestaService;
    }

    @GetMapping("/propuestas")
    public ResponseEntity<?> obtenerPropuestas() {
        List<PropuestaAsignacion> propuestas = propuestaService.obtenerPropuestas();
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
