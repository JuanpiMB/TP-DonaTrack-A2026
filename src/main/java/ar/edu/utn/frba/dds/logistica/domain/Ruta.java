package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;

import java.time.LocalDate;
import java.util.List;

public class Ruta {
    LocalDate fecha;
    EstadoRuta estadoRuta;
    PosicionCamion posicionCamion;
    List<String> destinos;
    Long idCamion;

}
