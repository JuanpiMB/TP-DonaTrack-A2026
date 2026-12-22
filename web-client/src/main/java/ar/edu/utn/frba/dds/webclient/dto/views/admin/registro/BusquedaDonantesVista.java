package ar.edu.utn.frba.dds.webclient.dto.views.admin.registro;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BusquedaDonantesVista {
    private String buscar;
    private List<DonanteOpcionVista> opciones;
    private int pagina;
    private int totalPaginas;
    private long totalElementos;

    public boolean isBuscando() {
        return buscar != null && !buscar.isBlank();
    }
}
