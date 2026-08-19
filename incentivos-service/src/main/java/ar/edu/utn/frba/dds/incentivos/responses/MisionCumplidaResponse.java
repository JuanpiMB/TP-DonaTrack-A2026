package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class MisionCumplidaResponse {

  private String misionId;
  private String titulo;
  private String descripcion;
  private LocalDateTime fechaCumplimiento;

  private MisionCumplidaResponse(String titulo, String descripcion, LocalDateTime fechaCumplimiento) {
    
    this.titulo = titulo;
    this.descripcion = descripcion;
    this.fechaCumplimiento = fechaCumplimiento;

  }

  public static MisionCumplidaResponse from(MisionCumplida misionCumplida) {

    return new MisionCumplidaResponse(
        misionCumplida.getMision().getTitulo(),
        misionCumplida.getMision().getDescripcion(),
        misionCumplida.getFechaCumplimiento()
    );
  }

}