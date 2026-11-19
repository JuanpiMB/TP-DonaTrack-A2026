package ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CandidataVista {
    private UUID idEntidad;
    private String nombre;
    // Promedio de los puntajes: solo ordena la lista
    private double score;
    // Uno por algoritmo, en el mismo orden que TarjetaDonacionVista.algoritmos
    private List<PuntajeVista> puntajes;

    // score y posicion quedan en null si el algoritmo no puntuó a esta entidad
    public record PuntajeVista(Double score, Integer posicion) {
    }
}
