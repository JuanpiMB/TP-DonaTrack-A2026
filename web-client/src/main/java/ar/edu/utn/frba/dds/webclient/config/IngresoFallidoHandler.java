package ar.edu.utn.frba.dds.webclient.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

public class IngresoFallidoHandler extends SimpleUrlAuthenticationFailureHandler {

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                      AuthenticationException exception) throws IOException {
    String destino = exception instanceof AuthenticationServiceException
        ? "/login?sin-servicio"
        : "/login?error";
    getRedirectStrategy().sendRedirect(request, response, destino);
  }
}
