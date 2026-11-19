package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.ContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DocumentoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.EntidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.PerfilDeContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.RepresentanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.RepresentanteNuevoDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.RepresentanteForm;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.RepresentanteVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrganizacionEntidadService {

  private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final Pattern SOLO_NUMEROS = Pattern.compile("^\\d{6,9}$");
  private static final String OBLIGATORIO = "Este campo es obligatorio.";

  private static final Map<String, String> MEDIOS = Map.of(
      "EMAIL", "Correo electrónico",
      "SMS", "SMS",
      "WHATSAPP", "WhatsApp");

  private final DonacionesApiService donacionesApiService;

  public EntidadDTO organizacion(UUID idEntidad) {
    return donacionesApiService.obtenerEntidad(idEntidad);
  }

  public List<RepresentanteVista> representantes(UUID idEntidad) {
    return donacionesApiService.obtenerRepresentantes(idEntidad).stream()
        .map(OrganizacionEntidadService::vista)
        .toList();
  }

  public void agregar(UUID idEntidad, RepresentanteForm form) {
    donacionesApiService.crearRepresentante(idEntidad, validarRepresentante(form));
  }

  public void modificar(UUID idEntidad, UUID idRepresentante, RepresentanteForm form) {
    donacionesApiService.modificarRepresentante(idEntidad, idRepresentante,
        validarRepresentante(form));
  }

  public void eliminar(UUID idEntidad, UUID idRepresentante) {
    donacionesApiService.eliminarRepresentante(idEntidad, idRepresentante);
  }

  public RepresentanteNuevoDTO validarRepresentante(RepresentanteForm form) {
    Map<String, String> errores = new LinkedHashMap<>();

    obligatorio(errores, "nombre", form.getNombre(), OBLIGATORIO);
    if (!mayorDeEdad(form.getFechaNacimiento())) {
      errores.put("fechaNacimiento",
          "Ingresá la fecha de nacimiento. Tiene que ser mayor de 18 años.");
    }
    if (vacio(form.getDocumento()) || !SOLO_NUMEROS.matcher(form.getDocumento().trim()).matches()) {
      errores.put("documento", "Ingresá el número sin puntos ni espacios.");
    }
    obligatorio(errores, "direccion", form.getDireccion(),
        "Ingresá la dirección completa, con calle y número.");
    if (vacio(form.getCorreo()) || !CORREO.matcher(form.getCorreo().trim()).matches()) {
      errores.put("correo", "Ingresá un correo válido, con arroba y dominio.");
    }
    if ("SMS".equals(form.getMedio())) {
      obligatorio(errores, "telefono", form.getTelefono(),
          "Cargá un teléfono para recibir avisos por SMS.");
    }
    if ("WHATSAPP".equals(form.getMedio())) {
      obligatorio(errores, "whatsapp", form.getWhatsapp(),
          "Cargá un WhatsApp para recibir avisos por ese medio.");
    }

    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }

    return new RepresentanteNuevoDTO(
        form.getNombre().trim(),
        vacio(form.getGenero()) ? "sin-especificar" : form.getGenero(),
        form.getFechaNacimiento(),
        form.getDireccion().trim(),
        List.of(new DocumentoDTO("DNI", form.getDocumento().trim())),
        contactos(form));
  }

  private static PerfilDeContactoDTO contactos(RepresentanteForm form) {
    List<ContactoDTO> contactos = new ArrayList<>();
    contactos.add(new ContactoDTO(form.getCorreo().trim().toLowerCase(Locale.ROOT), "EMAIL"));
    if (!vacio(form.getTelefono())) {
      contactos.add(new ContactoDTO(form.getTelefono().trim(), "SMS"));
    }
    if (!vacio(form.getWhatsapp())) {
      contactos.add(new ContactoDTO(form.getWhatsapp().trim(), "WHATSAPP"));
    }
    ContactoDTO predeterminado = contactos.stream()
        .filter(contacto -> contacto.getTipo().equals(form.getMedio()))
        .findFirst()
        .orElse(contactos.get(0));
    return new PerfilDeContactoDTO(contactos, predeterminado);
  }

  private static RepresentanteVista vista(RepresentanteDTO representante) {
    PerfilDeContactoDTO perfil = representante.getMedioContacto();
    String medio = perfil != null && perfil.getContactoPredeterminado() != null
        ? perfil.getContactoPredeterminado().getTipo()
        : "EMAIL";

    RepresentanteForm form = new RepresentanteForm();
    form.setNombre(representante.getNombre());
    form.setGenero(representante.getGenero());
    form.setDireccion(representante.getDireccion());
    form.setDocumento(documento(representante));
    form.setCorreo(contacto(perfil, "EMAIL"));
    form.setTelefono(contacto(perfil, "SMS"));
    form.setWhatsapp(contacto(perfil, "WHATSAPP"));
    form.setMedio(medio);
    // La API recibe la fecha sin hora y la devuelve como medianoche UTC
    if (representante.getFechaDeNacimiento() != null) {
      form.setFechaNacimiento(representante.getFechaDeNacimiento().toInstant()
          .atZone(ZoneOffset.UTC).toLocalDate().toString());
    }

    return new RepresentanteVista(
        representante.getId(),
        representante.getNombre(),
        form.getDocumento(),
        representante.getDireccion(),
        form.getCorreo(),
        form.getTelefono(),
        form.getWhatsapp(),
        MEDIOS.getOrDefault(medio, medio),
        form);
  }

  private static String documento(RepresentanteDTO representante) {
    if (representante.getDocumentos() == null || representante.getDocumentos().isEmpty()) {
      return null;
    }
    return representante.getDocumentos().get(0).getNumero();
  }

  private static String contacto(PerfilDeContactoDTO perfil, String tipo) {
    if (perfil == null || perfil.getContactos() == null) {
      return null;
    }
    return perfil.getContactos().stream()
        .filter(contacto -> tipo.equals(contacto.getTipo()))
        .map(ContactoDTO::getContacto)
        .findFirst()
        .orElse(null);
  }

  private static boolean mayorDeEdad(String fecha) {
    if (vacio(fecha)) {
      return false;
    }
    try {
      int edad = Period.between(LocalDate.parse(fecha), LocalDate.now()).getYears();
      return edad >= 18 && edad <= 120;
    } catch (DateTimeParseException e) {
      return false;
    }
  }

  private static void obligatorio(Map<String, String> errores, String campo, String valor,
                                  String mensaje) {
    if (vacio(valor)) {
      errores.put(campo, mensaje);
    }
  }

  private static boolean vacio(String valor) {
    return valor == null || valor.isBlank();
  }
}
