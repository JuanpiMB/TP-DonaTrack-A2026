package ar.edu.utn.frba.dds.webclient.dto.views.admin.registro;

import lombok.Data;

@Data
public class DonanteNuevoForm {
    private String tipoPersona = "humana";
    private String correo;

    private String humanaNombre;
    private String humanaApellido;
    private String humanaFechaNacimiento;
    private String humanaDocumento;
    private String humanaGenero;
    private String humanaDireccion;
    private String humanaTelefono;
    private String humanaWhatsapp;
    private String humanaMedio = "EMAIL";
    private String juridicaRazon;
    private String juridicaCuit;
    private String juridicaTipo;
    private String juridicaRubro;
    private String juridicaTelefono;
    private String juridicaMedio = "EMAIL";
}
