package ar.edu.utn.frba.dds.donaciones.models.entities.donaciones;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class itemDonacion {

    private Bien bienADonar;
    private Integer cantidad;
    private Boolean esUsado;
    private LocalDate fechaDeVencimiento;

//--------------------- GETTERS Y SETTERS -----------------------------

    public Bien getBienADonar() {
        return bienADonar;
    }

    public void setBienADonar(Bien bienADonar) {
        this.bienADonar = bienADonar;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Boolean getEsUsado() {
        return esUsado;
    }

    public void setEsUsado(Boolean esUsado) {
        this.esUsado = esUsado;
    }

    public LocalDate getFechaDeVencimiento() {
        return fechaDeVencimiento;
    }

    public void setFechaDeVencimiento(LocalDate fechaDeVencimiento) {
        this.fechaDeVencimiento = fechaDeVencimiento;
    }

    //----------------------------- METODOS ------------------------------

    public boolean estaVencido(){
        return fechaDeVencimiento.isBefore(LocalDate.now());
    }
}
