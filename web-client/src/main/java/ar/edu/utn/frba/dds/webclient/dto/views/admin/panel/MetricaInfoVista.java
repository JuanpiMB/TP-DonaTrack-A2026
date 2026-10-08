package ar.edu.utn.frba.dds.webclient.dto.views.admin.panel;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MetricaInfoVista {
    private String texto;
    private Integer cantidad;
    private String comparativa;
    private String claseComparativa;
}
