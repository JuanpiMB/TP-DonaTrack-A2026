package ar.edu.utn.frba.dds.donaciones.domain.importacion;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoImportacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Fetch;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ImportacionDonantes {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column
    @Enumerated(EnumType.STRING)
    private EstadoImportacion estado;

    @Column
    private String nombreArchivo;

    @Column
    private Integer totalProcesados = 0;

    @Column
    private Integer totalFilas = 0;

    @Column
    private Integer totalCreados = 0;

    @Column
    private Integer totalActualizados = 0;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> errores = new ArrayList<>();

    @Column
    private LocalDateTime inicio;

    @Column
    private LocalDateTime fin;
}
