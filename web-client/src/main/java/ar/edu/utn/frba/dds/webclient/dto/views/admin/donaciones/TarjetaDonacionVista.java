package ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class TarjetaDonacionVista {
    private UUID idResultante;
    private String codigo;
    private String bien;
    private String donante;
    private String cantidad;
    private String vencimiento;
    private String estado;
    private String estadoTexto;
    private String estadoClase;
    private UUID idPropuesta;
    private List<CandidataVista> candidatas;
    private String entidad;
    private List<EstadoDonacionVista> estados;
}
