package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.NonNull;

@Data
public class Categoria {

  @NonNull private String nombre;
  @NonNull private Integer nivel;
  private List<Mision> listaMisiones = new ArrayList<>();

  public void agregarMision(Mision mision) {
    listaMisiones.add(mision);
  }
}