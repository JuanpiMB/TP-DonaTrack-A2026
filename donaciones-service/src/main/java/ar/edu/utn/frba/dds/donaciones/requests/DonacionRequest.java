package ar.edu.utn.frba.dds.donaciones.requests;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnNotWarDeployment;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = false)
public record DonacionRequest(
        @NotNull(message = "El id del donante es obligatorio") Long donanteId,
        @NotEmpty(message = "La donación debe tener al menos un item") List<BienADonar> items,
        @NotNull (message = "La donacion debe tener un id asociado") Long donacionId
        ){

        public Long getDonanteId(){
                return this.donanteId;
        }
        public Long getDonacionId(){
                return this.donacionId;
        }
        public List<BienADonar> getItems(){
                return this.items;
        }

}

