package ar.edu.utn.frba.dds.webclient.config;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.api.IncentivosApiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
@RequiredArgsConstructor
public class CategoriaDonanteInterceptor implements HandlerInterceptor {

  public static final String ATRIBUTO = "categoriaDonante";

  private final IncentivosApiService incentivosApiService;

  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response,
                         Object handler, ModelAndView vista) {
    if (vista == null || vista.getViewName() == null || vista.getViewName().startsWith("redirect:")) {
      return;
    }
    HttpSession sesion = request.getSession(false);
    Object idDominio = sesion != null ? sesion.getAttribute("idDominio") : null;
    if (idDominio == null || !esDonanteHumano()) {
      return;
    }
    try {
      incentivosApiService.obtenerCategoria(UUID.fromString(idDominio.toString()))
          .ifPresent(categoria -> vista.addObject(ATRIBUTO, categoria.getNombre()));
    } catch (ServicioException e) {
    }
  }

  private static boolean esDonanteHumano() {
    Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
    return autenticacion != null && autenticacion.getAuthorities().stream()
        .anyMatch(autoridad -> "DONANTE_HUMANO".equals(autoridad.getAuthority()));
  }
}
