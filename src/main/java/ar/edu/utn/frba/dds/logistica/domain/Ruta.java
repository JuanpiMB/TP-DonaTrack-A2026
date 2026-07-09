package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ruta {
    private Long idRuta;
    private LocalDate fecha;
    private EstadoRuta estadoRuta;
    private PosicionCamion posicionCamion;
    private List<String> destinos;
    private Long idCamion;
}