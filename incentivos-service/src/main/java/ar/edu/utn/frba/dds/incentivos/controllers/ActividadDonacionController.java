package ar.edu.utn.frba.dds.incentivos.controllers;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.services.RegistroActividadService;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/incentivos/donaciones/{donacionId}/actividad")
@PreAuthorize("hasRole('ADMIN')")
public class ActividadDonacionController {

    private final RegistroActividadService registroActividadService;

    public ActividadDonacionController(RegistroActividadService registroActividadService) {
        this.registroActividadService = registroActividadService;
    }

    @PutMapping
    public ResponseEntity<?> registrarActividad(
            @PathVariable UUID donacionId,
            @RequestBody DonacionAsignadaEventoDTO evento) {

        conciliarDonacionId(donacionId, evento);
        registroActividadService.registrar(evento);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", Map.of("donacionId", donacionId)
        ));
    }

    private void conciliarDonacionId(UUID donacionId, DonacionAsignadaEventoDTO evento) {
        if (evento == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cuerpo del request no puede estar vacío"
            );
        }

        if (evento.getDonacionId() == null) {
            evento.setDonacionId(donacionId);
            return;
        }

        if (!evento.getDonacionId().equals(donacionId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El donacionId de la URL (" + donacionId + ") no coincide con el del cuerpo (" + evento.getDonacionId() + ")"
            );
        }
    }
}
