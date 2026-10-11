package ar.edu.utn.frba.dds.webclient.dto.views.admin.registro;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class DonacionNuevaForm {
    private String donanteId;
    private String descripcionGeneral;
    private List<BienNuevoForm> bienes = new ArrayList<>(List.of(new BienNuevoForm()));
}
