package ar.edu.utn.frba.dds.donaciones.requests;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.autoconfigure.condition.ConditionalOnNotWarDeployment;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = false)
public record DonacionRequest(
        @NotNull(message = "El id del donante es obligatorio") Long donanteId,
        @NotEmpty(message = "La donación debe tener al menos un item") List<ItemDonacionRequest> items
        ){

        public Long getDonanteId(){
                return this.donanteId;
        }

        public List<ItemDonacionRequest> getItems(){
                return this.items;
        }

}

