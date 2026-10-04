package ar.edu.utn.frba.dds.logistica.domain.ruta;

import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Indexed;
import dev.morphia.annotations.Transient;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity("ruta")
public class Ruta {
    @Id
    private UUID idRuta;

    private LocalDate fecha;

    @Indexed
    private EstadoRuta estadoRuta;

    @Transient
    private PosicionCamion posicionCamion;

    private List<String> destinos;

    @Indexed
    private UUID idCamion;

    public void iniciar() {
        this.estadoRuta = EstadoRuta.EN_CURSO;
    }

    public PosicionCamion actualizarPosicion(Double latitud, Double longitud, Double velocidadKmh, LocalDateTime timestamp) {
        PosicionCamion posicion = new PosicionCamion(latitud, longitud, velocidadKmh, timestamp);
        posicion.setIdRuta(this.idRuta);
        this.posicionCamion = posicion;
        return posicion;
    }
}