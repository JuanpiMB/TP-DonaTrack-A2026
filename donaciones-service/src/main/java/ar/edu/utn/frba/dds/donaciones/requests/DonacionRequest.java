package ar.edu.utn.frba.dds.donaciones.requests;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = false)
public record DonacionRequest(
        @NotNull(message = "El id del donante es obligatorio") UUID donanteId,
        @NotEmpty(message = "La donación debe tener al menos un item") List<BienADonar> items,
        String descripcionGeneral)
{

        public UUID getDonanteId(){
                return this.donanteId;
        }
        public List<BienADonar> getItems(){
                return this.items;
        }

}

