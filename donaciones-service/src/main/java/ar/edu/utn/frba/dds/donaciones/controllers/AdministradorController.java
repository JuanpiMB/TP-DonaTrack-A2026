package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.dto.PropuestaAsignacionDTO;
import ar.edu.utn.frba.dds.donaciones.dto.ResultadoImportacionDonantes;
import ar.edu.utn.frba.dds.donaciones.requests.AsignacionResultado;
import ar.edu.utn.frba.dds.donaciones.services.ImportacionDonantesService;
import ar.edu.utn.frba.dds.donaciones.services.PropuestaService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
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

    @PostMapping("/donantes/importar")
    public ResponseEntity<?> importarDonantes(@RequestParam("archivo") MultipartFile archivo) {
        ResultadoImportacionDonantes resultado = importacionDonantesService.importar(archivo);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", resultado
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
