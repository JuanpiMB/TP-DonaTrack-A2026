package ar.edu.utn.frba.dds.autenticacion.controllers;

import ar.edu.utn.frba.dds.autenticacion.requests.CambioClaveRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.CambioNombreRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.CuentaDonanteRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.IngresoGoogleRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.LoginRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RecuperacionClaveRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RefreshRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RegistroGoogleRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RegistroRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.RestablecimientoClaveRequest;
import ar.edu.utn.frba.dds.autenticacion.requests.VincularDominioRequest;
import ar.edu.utn.frba.dds.autenticacion.responses.CuentaCreadaResponse;
import ar.edu.utn.frba.dds.autenticacion.responses.TokensResponse;
import ar.edu.utn.frba.dds.autenticacion.services.ClaveService;
import ar.edu.utn.frba.dds.autenticacion.services.LoginService;
import ar.edu.utn.frba.dds.autenticacion.services.PerfilUsuarioService;
import ar.edu.utn.frba.dds.autenticacion.services.RecuperacionClaveService;
import ar.edu.utn.frba.dds.autenticacion.services.RegistroService;
import ar.edu.utn.frba.dds.autenticacion.utils.VerificadorGoogle;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final LoginService loginService;
  private final RegistroService registroService;
  private final ClaveService claveService;
  private final PerfilUsuarioService perfilUsuarioService;
  private final RecuperacionClaveService recuperacionClaveService;
  private final VerificadorGoogle verificadorGoogle;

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

  @PostMapping("/registro")
  public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequest request) {
    TokensResponse tokens = registroService.registrar(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(Map.of("status", "success", "data", tokens));
  }

  @PostMapping("/google")
  public ResponseEntity<?> ingresarConGoogle(@Valid @RequestBody IngresoGoogleRequest request) {
    TokensResponse tokens =
        loginService.ingresarConGoogle(verificadorGoogle.verificar(request.getIdToken()));
    return ResponseEntity.ok(Map.of("status", "success", "data", tokens));
  }

  @PostMapping("/google/registro")
  public ResponseEntity<?> registrarConGoogle(@Valid @RequestBody RegistroGoogleRequest request) {
    TokensResponse tokens = registroService.registrarConGoogle(
        verificadorGoogle.verificar(request.getIdToken()), request.getNombre(), request.getRol(),
        request.getTipoDonante());
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(Map.of("status", "success", "data", tokens));
  }

  @PostMapping("/admin/cuentas")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<?> crearCuentaDonante(@Valid @RequestBody CuentaDonanteRequest request) {
    CuentaCreadaResponse cuenta = registroService.crearCuentaDonante(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(Map.of("status", "success", "data", cuenta));
  }

  @PatchMapping("/usuario/dominio")
  @PreAuthorize("hasAnyRole('DONANTE', 'ENTIDAD')")
  public ResponseEntity<Void> vincularDominio(Authentication autenticacion,
                                              @Valid @RequestBody VincularDominioRequest request) {
    registroService.vincularDominio(autenticacion.getName(), request.getIdDominio());
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/usuario/clave")
  @PreAuthorize("hasAnyRole('DONANTE', 'ENTIDAD', 'ADMIN')")
  public ResponseEntity<Void> cambiarClave(Authentication autenticacion,
                                           @Valid @RequestBody CambioClaveRequest request) {
    claveService.cambiar(autenticacion.getName(), request.getClaveActual(),
        request.getClaveNueva());
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/usuario/nombre")
  @PreAuthorize("hasAnyRole('DONANTE', 'ENTIDAD', 'ADMIN')")
  public ResponseEntity<Void> cambiarNombre(Authentication autenticacion,
                                            @Valid @RequestBody CambioNombreRequest request) {
    perfilUsuarioService.cambiarNombre(autenticacion.getName(), request.getNombre());
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/clave/recuperacion")
  public ResponseEntity<Void> pedirRecuperacion(
      @Valid @RequestBody RecuperacionClaveRequest request) {
    recuperacionClaveService.solicitar(request.getCorreo());
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/clave/restablecimiento")
  public ResponseEntity<Void> restablecerClave(
      @Valid @RequestBody RestablecimientoClaveRequest request) {
    recuperacionClaveService.restablecer(request.getToken(), request.getClaveNueva());
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/usuario")
  @PreAuthorize("hasAnyRole('DONANTE', 'ENTIDAD')")
  public ResponseEntity<Void> borrarCuenta(Authentication autenticacion) {
    registroService.borrarCuenta(autenticacion.getName());
    return ResponseEntity.noContent().build();
  }
}
