package ar.edu.utn.frba.dds.webclient.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

public class IngresoExitosoHandler extends SavedRequestAwareAuthenticationSuccessHandler {

  @Override
  protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) {
    Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
    if (roles.contains("ROLE_ADMIN")) {
      return "/admin";
    }
    if (roles.contains("ROLE_ENTIDAD")) {
      return "/entidad";
    }
    if (roles.contains("ROLE_DONANTE")) {
      return "/donante";
    }
    if (roles.contains("ROLE_CHOFER")) {
      return "/chofer";
    }
    return "/";
  }
}
