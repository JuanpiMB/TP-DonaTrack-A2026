package ar.edu.utn.frba.dds.webclient.dto.views.entidad;

import lombok.Data;

@Data
public class NecesidadNuevaForm {
  private String subcategoriaId;
  private String bienDescripcion;
  private String cantidad;
  private String unidad;
  private String descripcion;
  private String tipoNecesidad = "RECURRENTE";
  private String periodo;
  private String motivo;
  private String esPerecedero;
  private String pesoKg;
  private String volumenM3;
}
