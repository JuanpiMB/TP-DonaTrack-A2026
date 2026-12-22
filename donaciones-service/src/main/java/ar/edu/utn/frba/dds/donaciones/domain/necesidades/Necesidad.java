package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "necesidad")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Necesidad {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_necesidad;

    @ManyToOne
    @JoinColumn(name = "id_entidad_beneficiaria")
    @JsonIgnore
    private EntidadBeneficiaria entidad;

    @Column
    private String descripcion;

    @Column
    private String motivo;

    @ManyToOne
    @JoinColumn(name = "id_subcategoria")
    private Subcategoria subcategoria;


    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "id_necesidad")
    private List<BienPedido> bienesPedidos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Periodo periodo;

    @Column(nullable = false)
    private boolean esExtraordinaria;

    @Column(name = "inicio_periodo_actual")
    private LocalDate inicioPeriodoActual;

    //----------------------------- METODOS ------------------------------

    public Necesidad(EntidadBeneficiaria entidad, Subcategoria subcategoria, String descripcion, List<BienPedido> bienes, Periodo periodo, Boolean esExtraordinaria){
        this.entidad = entidad;
        this.subcategoria = subcategoria;
        this.descripcion = descripcion;
        this.bienesPedidos = bienes;
        this.periodo = periodo;
        this.esExtraordinaria = esExtraordinaria;
    }

    // Una recurrente cuenta lo recibido por período: si empezó otro, lo cubierto vuelve a cero
    public void ponerAlDia(LocalDate hoy) {
        if (!cambioDePeriodo(hoy)) {
            return;
        }
        // Sin período registrado es una necesidad anterior a este control: solo se le pone fecha
        if (this.inicioPeriodoActual != null && this.bienesPedidos != null) {
            this.bienesPedidos.forEach(BienPedido::reiniciarCobertura);
        }
        this.inicioPeriodoActual = this.periodo.inicioDe(hoy);
    }

    public void retrocederPeriodo(LocalDate hoy) {
        LocalDate inicio = this.inicioPeriodoActual != null ? this.inicioPeriodoActual : this.periodo.inicioDe(hoy);
        this.inicioPeriodoActual = this.periodo.inicioDe(inicio.minusDays(1));
    }

    public boolean estaSatisfecha() {
        return estaSatisfecha(LocalDate.now());
    }

    // Extraordinaria: cuando se cubrieron todos los bienes. Recurrente: lo mismo, dentro del período en curso
    public boolean estaSatisfecha(LocalDate hoy) {
        if (this.bienesPedidos == null || this.bienesPedidos.isEmpty()) {
            return false;
        }
        if (cambioDePeriodo(hoy) && this.inicioPeriodoActual != null) {
            return false;
        }
        return this.bienesPedidos.stream()
                .allMatch(BienPedido::estaSatisfecho);
    }

    private boolean cambioDePeriodo(LocalDate hoy) {
        return !this.esExtraordinaria
                && this.periodo != null
                && !this.periodo.inicioDe(hoy).equals(this.inicioPeriodoActual);
    }

}
