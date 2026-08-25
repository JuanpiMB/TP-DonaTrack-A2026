package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDocumento;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.*;

@Embeddable
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Documento {

    @NonNull
    @Enumerated(EnumType.STRING)
    private TipoDocumento tipo;

    @NonNull
    private String numero;
}
