package ar.edu.utn.frba.dds.incentivos.models.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Insignia {

  private String id;
  private String nombre;
  private String descripcion;
  private boolean visible;
}
