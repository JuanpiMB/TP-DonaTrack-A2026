package ar.edu.utn.frba.dds.webclient.dto.views.donante;

import lombok.Data;

@Data
public class DonantePerfilForm {
  private String nombre;
  private String genero;
  private String fechaDeNacimiento;
  private String direccion;
  private String razonSocial;
  private String tipoOrganizacion;
  private String rubro;
  private String telefono;
  private String whatsapp;
  private String medioPredeterminado;
}
