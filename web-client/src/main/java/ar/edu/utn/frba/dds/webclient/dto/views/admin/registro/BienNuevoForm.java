package ar.edu.utn.frba.dds.webclient.dto.views.admin.registro;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class BienNuevoForm {
    private MultipartFile foto;
    private String descripcion;
    private String categoria;
    private String subcategoria;
    private String cantidad;
    private String unidad = "unidades";
    private String estado;
    private String vencimiento;
    private String pesoKg;
    private String volumenM3;
}
