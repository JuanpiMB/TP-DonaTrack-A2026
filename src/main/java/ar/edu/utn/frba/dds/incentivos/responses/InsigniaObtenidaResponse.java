package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.models.entities.InsigniaObtenida;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class InsigniaObtenidaResponse {

  private String nombre;
  private String descripcion;
  private String imagen;
  private LocalDateTime fechaObtencion;

  private InsigniaObtenidaResponse(String nombre, String descripcion, String imagen, LocalDateTime fechaObtencion) {

    this.nombre = nombre;
    this.descripcion = descripcion;
    this.imagen = imagen;
    this.fechaObtencion = fechaObtencion;

  }

  public static InsigniaObtenidaResponse from(InsigniaObtenida insigniaObtenida) {

    return new InsigniaObtenidaResponse(
        insigniaObtenida.getInsignia().getNombre(),
        insigniaObtenida.getInsignia().getDescripcion(),
        insigniaObtenida.getInsignia().getImagen(),
        insigniaObtenida.getFechaObtencion()
    );
  }

}