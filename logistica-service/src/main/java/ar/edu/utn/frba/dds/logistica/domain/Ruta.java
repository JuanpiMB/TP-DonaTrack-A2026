package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Transient;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity("ruta")
public class Ruta {
    @Id
    private Long idRuta;

    private LocalDate fecha;

    private EstadoRuta estadoRuta;
    @Transient
    private PosicionCamion posicionCamion;

    private List<String> destinos;
    private Long idCamion;

    public void iniciar() {
        this.estadoRuta = EstadoRuta.EN_CURSO;
    }

    public void actualizarPosicion(Double latitud, Double longitud, Double velocidadKmh, LocalDateTime timestamp) {
        this.posicionCamion = new PosicionCamion(latitud, longitud, velocidadKmh, timestamp);
    }
}