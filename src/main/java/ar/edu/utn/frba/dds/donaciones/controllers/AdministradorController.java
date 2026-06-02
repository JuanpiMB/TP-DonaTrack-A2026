package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.services.AsignacionResultado;
import ar.edu.utn.frba.dds.donaciones.services.PropuestaService;
import ar.edu.utn.frba.dds.incentivos.services.MisionesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/administrador") 
public class AdministradorController {
    private final PropuestaService propuestaService;
    private final MisionesService misionesService;

    public AdministradorController(PropuestaService propuestaService, MisionesService misionesService){
        this.propuestaService = propuestaService;
        this.misionesService = misionesService;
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
    public ResponseEntity<?> seleccionarEntidad(@RequestParam Long idPropuesta, @RequestParam Long idEntidad) {
        AsignacionResultado resultado = propuestaService.asignarEntidad(idPropuesta, idEntidad);
        misionesService.evaluarMisiones(
                resultado.donanteId(),
                resultado.destinatarioDonante(),
                resultado.donacion(),
                resultado.handleBluesky()
        );
        return ResponseEntity.ok(Map.of(
                "status",
                "success"
        ));
    }
}
