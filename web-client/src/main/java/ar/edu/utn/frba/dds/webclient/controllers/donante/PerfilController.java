package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.ContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonantePerfilDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.IncentivoService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.MetricaDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.MetricaPorPeriodoDTO;

@Controller
@RequestMapping("/donante/perfil")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class PerfilController {

	private final DonacionesApiService donacionesApiService;
	private final IncentivoService incentivoService;

	@GetMapping
	public String perfil(Model model, HttpSession sesion){
		UUID donanteId = UUID.fromString((String) sesion.getAttribute("idDominio"));

		try{
			DonantePerfilDTO donante = donacionesApiService.obtenerDonante(donanteId);
			model.addAttribute("donante", donante);
			model.addAttribute("edad", edadDe(donante.getFechaDeNacimiento()));
			model.addAttribute("correo", contacto(donante, "EMAIL"));
			model.addAttribute("telefono", contacto(donante, "SMS"));
			model.addAttribute("whatsapp", contacto(donante, "WHATSAPP"));
			model.addAttribute("medioPredeterminado", medioPredeterminado(donante));
		} catch (ServicioException e) {
			model.addAttribute("mensaje", "No pudimos cargar tus datos");
			model.addAttribute("tipoMensaje", "error");
		}

		if ("HUMANO".equals(sesion.getAttribute("tipoDonante"))) {
			try {
				model.addAttribute("metricas", incentivoService.metricas(donanteId).orElse(null));
				model.addAttribute("topeDonaciones", topeDonacionesDe(incentivoService.metricas(donanteId).orElse(null)));
			} catch (ServicioException e) {
				model.addAttribute("metricas", null);
				model.addAttribute("topeDonaciones", 1);
			}
		}
		return "donante/perfil";
	}

	private static Integer edadDe(Date fechaNacimiento) {
		if (fechaNacimiento == null) {
			return null;
		}
		LocalDate nacimiento = fechaNacimiento.toInstant()
				.atZone(ZoneId.systemDefault()).toLocalDate();
		return Period.between(nacimiento, LocalDate.now()).getYears();
	}

	private static String contacto(DonantePerfilDTO donante, String tipo) {
		if (donante.getPerfilDeContacto() == null
				|| donante.getPerfilDeContacto().getContactos() == null) {
			return null;
		}
		return donante.getPerfilDeContacto().getContactos().stream()
				.filter(c -> tipo.equals(c.getTipo()))
				.map(ContactoDTO::getContacto)
				.findFirst()
				.orElse(null);
	}

	private static String medioPredeterminado(DonantePerfilDTO donante) {
		if (donante.getPerfilDeContacto() == null
				|| donante.getPerfilDeContacto().getContactoPredeterminado() == null) {
			return "EMAIL";
		}
		return donante.getPerfilDeContacto().getContactoPredeterminado().getTipo();
	}

	private static int topeDonacionesDe(MetricaDonanteDTO metricas) {
		if (metricas == null || metricas.getHistoricoPorPeriodo() == null) {
			return 1;
		}
		int maximo = metricas.getHistoricoPorPeriodo().stream()
				.mapToInt(MetricaPorPeriodoDTO::getTotalDonaciones)
				.max()
				.orElse(1);
		return Math.max(1, maximo);
	}
}
