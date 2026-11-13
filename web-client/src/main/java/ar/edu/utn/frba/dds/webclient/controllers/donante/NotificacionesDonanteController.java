package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.NotificacionesDonanteService;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante/notificaciones")
@PreAuthorize("hasRole('DONANTE')")
@RequiredArgsConstructor
public class NotificacionesDonanteController {

  private final NotificacionesDonanteService notificacionesDonanteService;

  @GetMapping
  public String notificaciones(Model model) {
    try {
      model.addAttribute("notificaciones", notificacionesDonanteService.notificaciones());
    } catch (ServicioException e) {
      model.addAttribute("notificaciones", Collections.emptyList());
      model.addAttribute("mensajeNotificacionesError",
          "No pudimos consultar tus notificaciones. Intentá nuevamente.");
    }
    return "donante/notificaciones";
  }
}
