package ar.edu.utn.frba.dds.webclient.dto.logistica;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class RutaDTO {
  private UUID idRuta;
  private LocalDate fecha;
  private String estadoRuta;
  private List<String> destinos;
  private UUID idCamion;
}
