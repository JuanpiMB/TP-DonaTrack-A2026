package ar.edu.utn.frba.dds.autenticacion.controllers;

import ar.edu.utn.frba.dds.autenticacion.requests.LoginRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RefreshRequest;
import ar.edu.utn.frba.dds.autenticacion.responses.TokensResponse;
import ar.edu.utn.frba.dds.autenticacion.services.LoginService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final LoginService loginService;

  @PostMapping
  public ResponseEntity<?> ingresar(@Valid @RequestBody LoginRequest request) {
    TokensResponse tokens = loginService.ingresar(request.getCorreo(), request.getClave());
    return ResponseEntity.ok(Map.of("status", "success", "data", tokens));
  }

  @PostMapping("/refresh")
  public ResponseEntity<?> refrescar(@Valid @RequestBody RefreshRequest request) {
    TokensResponse tokens = loginService.refrescar(request.getRefreshToken());
    return ResponseEntity.ok(Map.of("status", "success", "data", tokens));
  }
}
