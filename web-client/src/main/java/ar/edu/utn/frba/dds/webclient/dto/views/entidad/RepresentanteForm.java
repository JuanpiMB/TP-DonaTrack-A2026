package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import lombok.Data;

@Data
public class RepresentanteForm {
  private String nombre;
  private String fechaNacimiento;
  private String documento;
  private String genero;
  private String direccion;
  private String correo;
  private String telefono;
  private String whatsapp;
  private String medio = "EMAIL";
}
