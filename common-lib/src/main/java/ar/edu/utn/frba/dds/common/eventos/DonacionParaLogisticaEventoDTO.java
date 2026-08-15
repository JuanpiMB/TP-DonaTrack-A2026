package ar.edu.utn.frba.dds.common.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonacionParaLogisticaEventoDTO {

  private Long idDonacionResultante;

  private String descripcionBien;

  private Integer cantidad;

  private Double pesoTotalKg;

  private Double volumenTotalM3;

  private Long entidadId;

  private String entidadRazonSocial;

  private String direccionEntidad;

  private Double latitudEntidad;

  private Double longitudEntidad;

  private DestinatarioNotificacionDTO entidadDestinatario;

  private Long donanteId;

  private DestinatarioNotificacionDTO donanteDestinatario;
}
