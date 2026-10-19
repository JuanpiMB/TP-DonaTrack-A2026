package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import lombok.Data;

@Data
public class RegistroForm {
  private String correo;
  private String clave;
  private String claveRepetida;
  private String tipoCuenta = "humana";

  private String humanaNombre;
  private String humanaApellido;
  private String humanaFechaNacimiento;
  private String humanaGenero;
  private String humanaDireccion;
  private String humanaTelefono;
  private String humanaWhatsapp;
  private String humanaMedio = "EMAIL";

  private String juridicaRazon;
  private String juridicaTipo;
  private String juridicaRubro;
  private String juridicaTelefono;
  private String juridicaMedio = "EMAIL";

  private String entidadRazon;
  private String entidadDireccion;
  private String entidadRepNombre;
  private String entidadRepApellido;
  private String entidadRepFechaNacimiento;
  private String entidadRepDocumento;
  private String entidadRepDireccion;
  private String entidadRepCorreo;

  private boolean terminos;
}
