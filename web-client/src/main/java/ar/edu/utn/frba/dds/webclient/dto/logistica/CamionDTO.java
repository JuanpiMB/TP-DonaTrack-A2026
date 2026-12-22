package ar.edu.utn.frba.dds.webclient.dto.logistica;

import java.util.UUID;
import lombok.Data;

@Data
public class CamionDTO {
  private UUID idCamion;
  private String patente;
  private Double capacidadVolumenM3;
  private Double alturaM;
  private Double capacidadCargaKG;
  private Boolean activo;
}
