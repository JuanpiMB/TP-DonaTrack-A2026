package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class BienADonarDTO {
    @JsonProperty("id_bien_a_donar")
    private UUID id;
    private BienDTO bien;
    private Integer cantidad;
    private Boolean esUsado;
    private LocalDate fechaDeVencimiento;
}
