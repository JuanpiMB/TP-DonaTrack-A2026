package ar.edu.utn.frba.dds.logistica.controllers;

import ar.edu.utn.frba.dds.logistica.requests.CallbackPlanificacionRequest;
import ar.edu.utn.frba.dds.logistica.services.FirmaWebhookVerifier;
import ar.edu.utn.frba.dds.logistica.services.PlanificacionRutasService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/logistica/rutas")
public class PlanificacionCallbackController {

  private final FirmaWebhookVerifier firmaVerifier;
  private final PlanificacionRutasService planificacionRutasService;
  private final ObjectMapper objectMapper;
  private final String clientSecret;

  public PlanificacionCallbackController(FirmaWebhookVerifier firmaVerifier,
                                         PlanificacionRutasService planificacionRutasService,
                                         ObjectMapper objectMapper,
                                         @Value("${route-generator.client-secret:}") String clientSecret) {
    this.firmaVerifier = firmaVerifier;
    this.planificacionRutasService = planificacionRutasService;
    this.objectMapper = objectMapper;
    this.clientSecret = clientSecret;
  }

  @PostMapping("/callback")
  public ResponseEntity<?> recibirCallback(
      @RequestBody String rawBody,
      @RequestHeader(value = "X-Signature", required = false) String firma) {

    if (!firmaVerifier.esValida(rawBody, firma, clientSecret)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Firma del webhook inválida");
    }

    CallbackPlanificacionRequest callback = parsear(rawBody);
    planificacionRutasService.procesarCallback(callback);

    return ResponseEntity.ok(Map.of("status", "success"));
  }

  private CallbackPlanificacionRequest parsear(String rawBody) {
    try {
      return objectMapper.readValue(rawBody, CallbackPlanificacionRequest.class);
    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payload del callback inválido");
    }
  }
}
