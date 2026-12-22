package ar.edu.utn.frba.dds.webclient.services.auth;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.ContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.CuentaGoogleNuevaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CuentaNuevaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonanteNuevoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.EntidadNuevaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.PerfilDeContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.RegistroForm;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.RepresentanteForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import ar.edu.utn.frba.dds.webclient.services.OrganizacionEntidadService;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class RegistroService {

  private static final Logger log = LoggerFactory.getLogger(RegistroService.class);
  private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final Set<String> TIPOS_ORGANIZACION =
      Set.of("GUBERNAMENTAL", "ONG", "EMPRESA", "INSTITUCION");
  private static final String OBLIGATORIO = "Este campo es obligatorio.";
  private static final Map<String, String> CAMPOS_REPRESENTANTE = Map.of(
      "nombre", "entidadRepNombre",
      "fechaNacimiento", "entidadRepFechaNacimiento",
      "documento", "entidadRepDocumento",
      "direccion", "entidadRepDireccion",
      "correo", "entidadRepCorreo");

  private final AutenticacionApiService autenticacionApiService;
  private final DonacionesApiService donacionesApiService;
  private final OrganizacionEntidadService organizacionEntidadService;

  public void registrarDonante(RegistroForm form, String idTokenGoogle) {
    boolean humana = "humana".equals(form.getTipoCuenta());
    validar(form, idTokenGoogle != null, errores -> {
      if (humana) {
        validarHumana(form, errores);
      } else {
        validarJuridica(form, errores);
      }
    });

    String token = crearCuenta(form, nombreParaMostrar(form, humana), "DONANTE",
        humana ? "HUMANO" : "JURIDICO", idTokenGoogle);
    DonanteNuevoDTO donante = donanteNuevo(form, humana);
    vincular(token, () -> donacionesApiService.crearDonante(donante, token).getId());
  }

  public void registrarEntidad(RegistroForm form, String idTokenGoogle) {
    validar(form, idTokenGoogle != null, errores -> validarEntidad(form, errores));

    String razonSocial = form.getEntidadRazon().trim();
    String token = crearCuenta(form, razonSocial, "ENTIDAD", null, idTokenGoogle);
    EntidadNuevaDTO entidad = new EntidadNuevaDTO(razonSocial, form.getEntidadDireccion().trim());
    vincular(token, () -> donacionesApiService.crearEntidad(entidad, token).getId());
  }

  private String crearCuenta(RegistroForm form, String nombre, String rol, String tipoDonante,
                             String idTokenGoogle) {
    try {
      if (idTokenGoogle != null) {
        return autenticacionApiService.registrarConGoogle(
            new CuentaGoogleNuevaDTO(idTokenGoogle, nombre, rol, tipoDonante)).getAccessToken();
      }
      return autenticacionApiService.registrar(new CuentaNuevaDTO(
          form.getCorreo().trim(), form.getClave(), nombre, rol, tipoDonante)).getAccessToken();
    } catch (ServicioException e) {
      int estado = e.getCause() instanceof WebClientResponseException respuesta
          ? respuesta.getStatusCode().value() : 0;
      if (estado == 409) {
        throw new ValidacionException(
            Map.of("correoRegistrado", "Ese correo ya tiene una cuenta."));
      }
      if (estado == 401 && idTokenGoogle != null) {
        throw new ValidacionException(Map.of("google", "Tu ingreso con Google venció."));
      }
      throw e;
    }
  }

  private void vincular(String token, Supplier<UUID> alta) {
    try {
      autenticacionApiService.vincularDominio(token, alta.get());
    } catch (ServicioException e) {
      deshacerCuenta(token);
      throw e;
    }
  }

  private void deshacerCuenta(String token) {
    try {
      autenticacionApiService.borrarCuenta(token);
    } catch (ServicioException e) {
      log.error("No se pudo borrar una cuenta que quedó registrada a medias");
    }
  }

  private void validar(RegistroForm form, boolean conGoogle,
                       Consumer<Map<String, String>> validarTipo) {
    Map<String, String> errores = new LinkedHashMap<>();
    if (!conGoogle) {
      validarCuenta(form, errores);
    }
    validarTipo.accept(errores);
    if (!form.isTerminos()) {
      errores.put("terminos", "Tenés que aceptar los términos para crear la cuenta.");
    }
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
  }

  private void validarCuenta(RegistroForm form, Map<String, String> errores) {
    if (vacio(form.getCorreo()) || !CORREO.matcher(form.getCorreo().trim()).matches()) {
      errores.put("correo", "Ingresá un correo válido, con arroba y dominio.");
    }
    if (form.getClave() == null || form.getClave().length() < 8) {
      errores.put("clave", "Ingresá una contraseña de al menos 8 caracteres.");
    }
    if (form.getClaveRepetida() == null || !form.getClaveRepetida().equals(form.getClave())) {
      errores.put("claveRepetida", "Repetí exactamente la misma contraseña.");
    }
  }

  private void validarHumana(RegistroForm form, Map<String, String> errores) {
    obligatorio(errores, "humanaNombre", form.getHumanaNombre(), OBLIGATORIO);
    obligatorio(errores, "humanaApellido", form.getHumanaApellido(), OBLIGATORIO);
    if (!edadValida(form.getHumanaFechaNacimiento())) {
      errores.put("humanaFechaNacimiento",
          "Ingresá tu fecha de nacimiento. Tenés que ser mayor de 18 años.");
    }
    obligatorio(errores, "humanaDireccion", form.getHumanaDireccion(),
        "Ingresá la dirección completa, con calle y número.");
    if ("SMS".equals(form.getHumanaMedio())) {
      obligatorio(errores, "humanaTelefono", form.getHumanaTelefono(),
          "Cargá un teléfono para recibir avisos por SMS.");
    }
    if ("WHATSAPP".equals(form.getHumanaMedio())) {
      obligatorio(errores, "humanaWhatsapp", form.getHumanaWhatsapp(),
          "Cargá un WhatsApp para recibir avisos por ese medio.");
    }
  }

  private void validarJuridica(RegistroForm form, Map<String, String> errores) {
    obligatorio(errores, "juridicaRazon", form.getJuridicaRazon(),
        "Ingresá la razón social tal como figura en el CUIT.");
    if (!TIPOS_ORGANIZACION.contains(String.valueOf(form.getJuridicaTipo()))) {
      errores.put("juridicaTipo", "Elegí una opción de la lista.");
    }
    obligatorio(errores, "juridicaRubro", form.getJuridicaRubro(), OBLIGATORIO);
    obligatorio(errores, "juridicaTelefono", form.getJuridicaTelefono(),
        "Ingresá un teléfono con código de área.");
  }

  private void validarEntidad(RegistroForm form, Map<String, String> errores) {
    obligatorio(errores, "entidadRazon", form.getEntidadRazon(),
        "Ingresá la razón social tal como figura en el CUIT.");
    obligatorio(errores, "entidadDireccion", form.getEntidadDireccion(),
        "Ingresá la dirección completa, con calle y número.");
    obligatorio(errores, "entidadRepNombre", form.getEntidadRepNombre(), OBLIGATORIO);
    obligatorio(errores, "entidadRepApellido", form.getEntidadRepApellido(), OBLIGATORIO);
    try {
      organizacionEntidadService.validarRepresentante(representanteDe(form));
    } catch (ValidacionException e) {
      e.getErrores().forEach((campo, mensaje) -> {
        String campoRegistro = CAMPOS_REPRESENTANTE.get(campo);
        if (campoRegistro != null) {
          errores.putIfAbsent(campoRegistro, mensaje);
        }
      });
    }
  }

  public RepresentanteForm representanteDe(RegistroForm form) {
    RepresentanteForm representante = new RepresentanteForm();
    representante.setNombre((Objects.toString(form.getEntidadRepNombre(), "").trim() + " "
        + Objects.toString(form.getEntidadRepApellido(), "").trim()).trim());
    representante.setFechaNacimiento(form.getEntidadRepFechaNacimiento());
    representante.setDocumento(form.getEntidadRepDocumento());
    representante.setDireccion(form.getEntidadRepDireccion());
    representante.setCorreo(form.getEntidadRepCorreo());
    return representante;
  }

  private static DonanteNuevoDTO donanteNuevo(RegistroForm form, boolean humana) {
    DonanteNuevoDTO donante = new DonanteNuevoDTO();
    String correo = form.getCorreo().trim().toLowerCase(Locale.ROOT);
    if (humana) {
      donante.setTipo("HUMANO");
      donante.setNombre(nombreParaMostrar(form, true));
      donante.setGenero(vacio(form.getHumanaGenero()) ? "sin-especificar" : form.getHumanaGenero());
      donante.setFechaNacimiento(form.getHumanaFechaNacimiento());
      donante.setDireccion(form.getHumanaDireccion().trim());
      donante.setContacto(contactos(correo, form.getHumanaTelefono(), form.getHumanaWhatsapp(),
          form.getHumanaMedio()));
    } else {
      donante.setTipo("JURIDICO");
      donante.setRazonSocial(form.getJuridicaRazon().trim());
      donante.setTipoOrganizacion(form.getJuridicaTipo());
      donante.setRubro(form.getJuridicaRubro().trim());
      donante.setRepresentantes(List.of());
      String whatsapp =
          "WHATSAPP".equals(form.getJuridicaMedio()) ? form.getJuridicaTelefono() : null;
      donante.setContacto(contactos(correo, form.getJuridicaTelefono(), whatsapp,
          form.getJuridicaMedio()));
    }
    return donante;
  }

  private static PerfilDeContactoDTO contactos(String correo, String telefono, String whatsapp,
                                               String medio) {
    List<ContactoDTO> contactos = new ArrayList<>();
    contactos.add(new ContactoDTO(correo, "EMAIL"));
    if (!vacio(telefono)) {
      contactos.add(new ContactoDTO(telefono.trim(), "SMS"));
    }
    if (!vacio(whatsapp)) {
      contactos.add(new ContactoDTO(whatsapp.trim(), "WHATSAPP"));
    }
    ContactoDTO predeterminado = contactos.stream()
        .filter(contacto -> contacto.getTipo().equals(medio))
        .findFirst()
        .orElse(contactos.get(0));
    return new PerfilDeContactoDTO(contactos, predeterminado);
  }

  private static String nombreParaMostrar(RegistroForm form, boolean humana) {
    return humana
        ? form.getHumanaNombre().trim() + " " + form.getHumanaApellido().trim()
        : form.getJuridicaRazon().trim();
  }

  private static boolean edadValida(String fecha) {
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
