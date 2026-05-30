package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class Categoria {

  @NonNull private String nombre;
  @NonNull private Integer nivel;
  private List<Mision> listaMisiones = new ArrayList<>();

  public void agregarMision(Mision mision) {
    listaMisiones.add(mision);
  }
}