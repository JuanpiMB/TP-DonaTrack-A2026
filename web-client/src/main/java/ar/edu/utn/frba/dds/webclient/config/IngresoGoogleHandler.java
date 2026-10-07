package ar.edu.utn.frba.dds.webclient.config;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.RegistroGoogle;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.auth.AutenticacionApiService;
import ar.edu.utn.frba.dds.webclient.services.auth.SesionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class IngresoGoogleHandler implements AuthenticationSuccessHandler {

  private final AutenticacionApiService autenticacionApiService;
  private final SesionService sesionService;
  private final SecurityContextRepository contextos = new HttpSessionSecurityContextRepository();
  private final IngresoExitosoHandler ingresoExitoso = new IngresoExitosoHandler();

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication autenticacion)
      throws IOException, ServletException {
    OidcUser google = (OidcUser) autenticacion.getPrincipal();
    String idToken = google.getIdToken().getTokenValue();
    String correo = google.getEmail().trim().toLowerCase(Locale.ROOT);
    guardar(SecurityContextHolder.createEmptyContext(), request, response);

    TokensDTO tokens;
    try {
      tokens = autenticacionApiService.ingresarConGoogle(idToken);
    } catch (ServicioException e) {
      int estado = e.getCause() instanceof WebClientResponseException respuesta
          ? respuesta.getStatusCode().value() : 0;
      if (estado == 404) {
        request.getSession().setAttribute(RegistroGoogle.EN_SESION,
            new RegistroGoogle(idToken, correo, google.getGivenName(), google.getFamilyName()));
        response.sendRedirect(request.getContextPath() + "/registro");
      } else if (estado == 409) {
        response.sendRedirect(request.getContextPath() + "/login?cuenta-con-clave");
      } else if (estado == 401) {
        response.sendRedirect(request.getContextPath() + "/login?google-error");
      } else {
        response.sendRedirect(request.getContextPath() + "/login?sin-servicio");
      }
      return;
    }

    Authentication nuestra = sesionService.abrir(tokens, correo, SesionService.PROVEEDOR_GOOGLE);
    SecurityContext contexto = SecurityContextHolder.createEmptyContext();
    contexto.setAuthentication(nuestra);
    guardar(contexto, request, response);
    ingresoExitoso.onAuthenticationSuccess(request, response, nuestra);
  }

  private void guardar(SecurityContext contexto, HttpServletRequest request,
                       HttpServletResponse response) {
    SecurityContextHolder.setContext(contexto);
    contextos.saveContext(contexto, request, response);
  }
}
