package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.ContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DocumentoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonanteNuevoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.EstadoImportacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.PerfilDeContactoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.ResultadoImportacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonanteNuevoForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class DonanteNuevoAdminService {

    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern SOLO_NUMEROS = Pattern.compile("^\\d{6,9}$");
    private static final Pattern CUIT = Pattern.compile("^\\d{2}-\\d{8}-\\d$");
    private static final Set<String> TIPOS_ORGANIZACION =
            Set.of("GUBERNAMENTAL", "ONG", "EMPRESA", "INSTITUCION");
    private static final String OBLIGATORIO = "Este campo es obligatorio.";

    private final DonacionesApiService donacionesApiService;

    public UUID registrar(DonanteNuevoForm form) {
        boolean humana = !"juridica".equals(form.getTipoPersona());
        Map<String, String> errores = new LinkedHashMap<>();

        if (vacio(form.getCorreo()) || !CORREO.matcher(form.getCorreo().trim()).matches()) {
            errores.put("correo", "Ingresá un correo válido, con arroba y dominio.");
        }
        if (humana) {
            validarHumana(form, errores);
        } else {
            validarJuridica(form, errores);
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        try {
            return donacionesApiService.registrarDonanteConCuenta(humana ? humana(form) : juridica(form)).getId();
        } catch (ServicioException e) {
            if (e.getCause() instanceof WebClientResponseException.Conflict) {
                throw new ValidacionException(Map.of("correo",
                        "Ese correo ya está registrado. Si es un donante, cargale la donación directamente."));
            }
            throw e;
        }
    }

    public int cuentasPendientes() {
        return donacionesApiService.contarCuentasPendientes();
    }

    public ResultadoImportacionDTO crearCuentasPendientes() {
        return donacionesApiService.crearCuentasPendientes();
    }

    public EstadoImportacionDTO importar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ValidacionException(Map.of("archivo", "Elegí un archivo CSV."));
        }
        String nombre = String.valueOf(archivo.getOriginalFilename()).toLowerCase(Locale.ROOT);
        if (!nombre.endsWith(".csv")) {
            throw new ValidacionException(Map.of("archivo", "El archivo tiene que ser .csv."));
        }
        try {
            return donacionesApiService.importarDonantes(archivo);
        } catch (ServicioException e) {
            if (e.getCause() instanceof WebClientResponseException.Conflict) {
                throw new ValidacionException(Map.of("archivo",
                        "Ya hay una importación en curso. Esperá a que termine para subir otro archivo."));
            }
            throw e;
        }
    }

    public Optional<EstadoImportacionDTO> importacionActual() {
        return donacionesApiService.importacionActual();
    }

    private void validarHumana(DonanteNuevoForm form, Map<String, String> errores) {
        obligatorio(errores, "humanaNombre", form.getHumanaNombre(), OBLIGATORIO);
        obligatorio(errores, "humanaApellido", form.getHumanaApellido(), OBLIGATORIO);
        if (!mayorDeEdad(form.getHumanaFechaNacimiento())) {
            errores.put("humanaFechaNacimiento",
                    "Ingresá la fecha de nacimiento. Tiene que ser mayor de 18 años.");
        }
        if (vacio(form.getHumanaDocumento())
                || !SOLO_NUMEROS.matcher(form.getHumanaDocumento().trim()).matches()) {
            errores.put("humanaDocumento", "Ingresá el número sin puntos ni espacios.");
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

    private void validarJuridica(DonanteNuevoForm form, Map<String, String> errores) {
        obligatorio(errores, "juridicaRazon", form.getJuridicaRazon(),
                "Ingresá la razón social tal como figura en el CUIT.");
        if (!vacio(form.getJuridicaCuit()) && !CUIT.matcher(form.getJuridicaCuit().trim()).matches()) {
            errores.put("juridicaCuit", "Ingresá el CUIT con guiones, por ejemplo 30-12345678-9.");
        }
        if (!TIPOS_ORGANIZACION.contains(String.valueOf(form.getJuridicaTipo()))) {
            errores.put("juridicaTipo", "Elegí una opción de la lista.");
        }
        obligatorio(errores, "juridicaRubro", form.getJuridicaRubro(), OBLIGATORIO);
        obligatorio(errores, "juridicaTelefono", form.getJuridicaTelefono(),
                "Ingresá un teléfono con código de área.");
    }

    private DonanteNuevoDTO humana(DonanteNuevoForm form) {
        DonanteNuevoDTO donante = new DonanteNuevoDTO();
        donante.setTipo("HUMANO");
        donante.setNombre(form.getHumanaNombre().trim() + " " + form.getHumanaApellido().trim());
        donante.setGenero(vacio(form.getHumanaGenero()) ? "sin-especificar" : form.getHumanaGenero());
        donante.setFechaNacimiento(form.getHumanaFechaNacimiento());
        donante.setDireccion(form.getHumanaDireccion().trim());
        donante.setDocumentos(List.of(new DocumentoDTO("DNI", form.getHumanaDocumento().trim())));
        donante.setContacto(contactos(correo(form), form.getHumanaTelefono(), form.getHumanaWhatsapp(),
                form.getHumanaMedio()));
        return donante;
    }

    private DonanteNuevoDTO juridica(DonanteNuevoForm form) {
        DonanteNuevoDTO donante = new DonanteNuevoDTO();
        donante.setTipo("JURIDICO");
        donante.setRazonSocial(form.getJuridicaRazon().trim());
        donante.setTipoOrganizacion(form.getJuridicaTipo());
        donante.setRubro(form.getJuridicaRubro().trim());
        donante.setRepresentantes(List.of());
        if (!vacio(form.getJuridicaCuit())) {
            donante.setDocumentos(List.of(new DocumentoDTO("CUIT", form.getJuridicaCuit().trim())));
        }
        String whatsapp = "WHATSAPP".equals(form.getJuridicaMedio()) ? form.getJuridicaTelefono() : null;
        donante.setContacto(contactos(correo(form), form.getJuridicaTelefono(), whatsapp,
                form.getJuridicaMedio()));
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

    private static String correo(DonanteNuevoForm form) {
        return form.getCorreo().trim().toLowerCase(Locale.ROOT);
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
