package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import lombok.Data;

public abstract class EstadoDonacion {

    protected void operacionNoPermitida() {
        throw new IllegalStateException("No se puede realizar la operacion en este estado");
    }
    public void asignar(DonacionResultante donacion, EntidadBeneficiaria entidadBeneficiaria){ operacionNoPermitida();};
    public void planificarRuta(DonacionResultante donacion){operacionNoPermitida();}
    public void iniciarTraslado(DonacionResultante donacion){operacionNoPermitida();}
    public void entregar(DonacionResultante donacion){operacionNoPermitida();}
    public void marcarComoFallida(DonacionResultante donacion, String justificacion){operacionNoPermitida();}
    public void volverADeposito(DonacionResultante donacion){operacionNoPermitida();}
    public void vencer(DonacionResultante donacion){operacionNoPermitida();}
}
