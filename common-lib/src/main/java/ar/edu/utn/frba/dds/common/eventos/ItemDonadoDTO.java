package ar.edu.utn.frba.dds.common.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemDonadoDTO {
    private Integer cantidad;
    private String categoriaNombre;
}
