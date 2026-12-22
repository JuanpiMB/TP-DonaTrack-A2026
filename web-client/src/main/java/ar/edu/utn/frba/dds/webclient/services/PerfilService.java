package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.ContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonantePerfilCambioDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonantePerfilDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.PerfilDeContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.DonantePerfilForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.auth.AutenticacionApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class PerfilService {

  private static final int LARGO_MAXIMO = 150;
  private static final Pattern TELEFONO = Pattern.compile("^\\+?[0-9 ()\\-]{6,25}$");
  private static final Set<String> GENEROS =
      Set.of("femenino", "masculino", "no-binario", "otro", "sin-especificar");
  private static final Set<String> ORGANIZACIONES =
      Set.of("GUBERNAMENTAL", "ONG", "EMPRESA", "INSTITUCION");
  private static final Set<String> MEDIOS = Set.of("EMAIL", "SMS", "WHATSAPP");

  private final DonacionesApiService donacionesApiService;
  private final AutenticacionApiService autenticacionApiService;
  private final ObjectMapper objectMapper;

  public DonantePerfilForm formularioDe(DonantePerfilDTO donante) {
    DonantePerfilForm form = new DonantePerfilForm();
    form.setNombre(donante.getNombre());
    form.setGenero(donante.getGenero());
    if (donante.getFechaDeNacimiento() != null) {
      form.setFechaDeNacimiento(donante.getFechaDeNacimiento().toInstant()
          .atZone(ZoneId.systemDefault()).toLocalDate().toString());
    }
    form.setDireccion(donante.getDireccion());
    form.setRazonSocial(donante.getRazonSocial());
    form.setTipoOrganizacion(donante.getTipoOrganizacion());
    form.setRubro(donante.getRubro());
    form.setTelefono(contacto(donante.getPerfilDeContacto(), "SMS"));
    form.setWhatsapp(contacto(donante.getPerfilDeContacto(), "WHATSAPP"));
    PerfilDeContactoDTO perfil = donante.getPerfilDeContacto();
    form.setMedioPredeterminado(perfil != null && perfil.getContactoPredeterminado() != null
        ? perfil.getContactoPredeterminado().getTipo()
        : "EMAIL");
    return form;
  }

  public String actualizarDonante(UUID idDonante, boolean humano, DonantePerfilForm form) {
    Map<String, String> errores = new LinkedHashMap<>();
    if (humano) {
      texto(errores, "nombre", form.getNombre(), true, "Ingresá tu nombre completo.");
      texto(errores, "direccion", form.getDireccion(), false, null);
      if (!vacio(form.getGenero()) && !GENEROS.contains(form.getGenero())) {
        errores.put("genero", "Elegí una opción de la lista.");
      }
      validarFechaDeNacimiento(errores, form.getFechaDeNacimiento());
    } else {
      texto(errores, "razonSocial", form.getRazonSocial(), true, "Ingresá la razón social.");
      texto(errores, "rubro", form.getRubro(), true, "Ingresá el rubro.");
      if (!ORGANIZACIONES.contains(String.valueOf(form.getTipoOrganizacion()))) {
        errores.put("tipoOrganizacion", "Elegí el tipo de organización.");
      }
    }
    validarTelefono(errores, "telefono", form.getTelefono());
    validarTelefono(errores, "whatsapp", form.getWhatsapp());
    String medio = MEDIOS.contains(String.valueOf(form.getMedioPredeterminado()))
        ? form.getMedioPredeterminado() : "EMAIL";
    if ("SMS".equals(medio) && vacio(form.getTelefono())) {
      errores.putIfAbsent("telefono", "Cargá un teléfono para recibir avisos por SMS.");
    }
    if ("WHATSAPP".equals(medio) && vacio(form.getWhatsapp())) {
      errores.putIfAbsent("whatsapp", "Cargá un WhatsApp para recibir avisos por ese medio.");
    }
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }

    DonantePerfilCambioDTO cambios = humano
        ? new DonantePerfilCambioDTO(limpio(form.getNombre()), limpio(form.getGenero()),
            limpio(form.getFechaDeNacimiento()), limpio(form.getDireccion()), null, null, null,
            limpio(form.getTelefono()), limpio(form.getWhatsapp()), medio)
        : new DonantePerfilCambioDTO(null, null, null, null, limpio(form.getRazonSocial()),
            form.getTipoOrganizacion(), limpio(form.getRubro()),
            limpio(form.getTelefono()), limpio(form.getWhatsapp()), medio);
    try {
      donacionesApiService.actualizarDonante(idDonante, cambios);
    } catch (ServicioException e) {
      throw conErroresDeLaApi(e);
    }

    String nombre = humano ? cambios.nombre() : cambios.razonSocial();
    autenticacionApiService.cambiarNombre(nombre);
    return nombre;
  }

  public String actualizarEntidad(UUID idEntidad, String razonSocial, String direccion) {
    Map<String, String> errores = new LinkedHashMap<>();
    texto(errores, "razonSocial", razonSocial, true, "Ingresá la razón social.");
    texto(errores, "direccion", direccion, true, "Ingresá la dirección.");
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
    try {
      donacionesApiService.actualizarEntidad(idEntidad, limpio(razonSocial), limpio(direccion));
    } catch (ServicioException e) {
      throw conErroresDeLaApi(e);
    }
    autenticacionApiService.cambiarNombre(limpio(razonSocial));
    return limpio(razonSocial);
  }

  public String actualizarNombre(String nombre) {
    Map<String, String> errores = new LinkedHashMap<>();
    texto(errores, "nombre", nombre, true, "Ingresá tu nombre.");
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
    autenticacionApiService.cambiarNombre(limpio(nombre));
    return limpio(nombre);
  }

  private RuntimeException conErroresDeLaApi(ServicioException e) {
    if (!(e.getCause() instanceof WebClientResponseException respuesta)
        || respuesta.getStatusCode().value() != 400) {
      return e;
    }
    Map<String, String> errores = new LinkedHashMap<>();
    try {
      JsonNode cuerpo = objectMapper.readTree(respuesta.getResponseBodyAsString());
      cuerpo.path("errores").fields()
          .forEachRemaining(error -> errores.put(error.getKey(), error.getValue().asText()));
    } catch (JsonProcessingException ex) {
      return e;
    }
    return errores.isEmpty() ? e : new ValidacionException(errores);
  }

  private static void validarFechaDeNacimiento(Map<String, String> errores, String fecha) {
    if (vacio(fecha)) {
      return;
    }
    try {
      LocalDate nacimiento = LocalDate.parse(fecha.trim());
      if (nacimiento.isAfter(LocalDate.now().minusYears(18))) {
        errores.put("fechaDeNacimiento", "Tenés que ser mayor de 18 años.");
      } else if (nacimiento.isBefore(LocalDate.now().minusYears(120))) {
        errores.put("fechaDeNacimiento", "Revisá el año de la fecha.");
      }
    } catch (DateTimeParseException e) {
      errores.put("fechaDeNacimiento", "Ingresá una fecha válida.");
    }
  }

  private static void validarTelefono(Map<String, String> errores, String campo, String valor) {
    if (!vacio(valor) && !TELEFONO.matcher(valor.trim()).matches()) {
      errores.put(campo, "Usá solo números, espacios, guiones o el signo +.");
    }
  }

  private static void texto(Map<String, String> errores, String campo, String valor,
                            boolean obligatorio, String siFalta) {
    if (vacio(valor)) {
      if (obligatorio) {
        errores.put(campo, siFalta);
      }
    } else if (valor.trim().length() > LARGO_MAXIMO) {
      errores.put(campo, "Puede tener hasta " + LARGO_MAXIMO + " caracteres.");
    }
  }

  private static String contacto(PerfilDeContactoDTO perfil, String tipo) {
    if (perfil == null || perfil.getContactos() == null) {
      return null;
    }
    return perfil.getContactos().stream()
        .filter(c -> tipo.equals(c.getTipo()))
        .map(ContactoDTO::getContacto)
        .findFirst()
        .orElse(null);
  }

  private static boolean vacio(String valor) {
    return valor == null || valor.isBlank();
  }

  private static String limpio(String valor) {
    return vacio(valor) ? null : valor.trim().replaceAll("\\s+", " ");
  }
}
