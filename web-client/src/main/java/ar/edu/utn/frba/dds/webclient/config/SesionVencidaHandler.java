package ar.edu.utn.frba.dds.webclient.config;

import ar.edu.utn.frba.dds.webclient.exceptions.SesionVencidaException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class SesionVencidaHandler {

  @ExceptionHandler(SesionVencidaException.class)
  public String sesionVencida(HttpServletRequest request) {
    HttpSession sesion = request.getSession(false);
    if (sesion != null) {
      sesion.invalidate();
    }
    SecurityContextHolder.clearContext();
    return "redirect:/login?vencida";
  }
}
