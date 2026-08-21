package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RankingMensualId implements Serializable {

    private int mes;

    private int anio;
}