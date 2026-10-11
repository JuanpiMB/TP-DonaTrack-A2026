package ar.edu.utn.frba.dds.webclient.config;

import ar.edu.utn.frba.dds.webclient.services.auth.SesionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class ClaveTemporalInterceptor implements HandlerInterceptor {

  public static final String PAGINA = "/cuenta/clave-temporal";

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler) throws Exception {
    HttpSession sesion = request.getSession(false);
    if (sesion != null && Boolean.TRUE.equals(sesion.getAttribute(SesionService.DEBE_CAMBIAR_CLAVE))) {
      response.sendRedirect(request.getContextPath() + PAGINA);
      return false;
    }
    return true;
  }
}
