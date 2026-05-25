package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import lombok.Data;

public interface EstadoDonacion {
    public HistorialEstados asignar(Donacion donacion, EntidadBeneficiaria entidadBeneficiaria);
    public HistorialEstados planificar(Donacion donacion);
    public HistorialEstados iniciarTraslado(Donacion donacion);
    public HistorialEstados confirmarEntrega(Donacion donacion);
    public HistorialEstados marcarFallida(Donacion donacion, String motivo);
    public HistorialEstados volverADeposito(Donacion donacion);
    public HistorialEstados marcarVencida(Donacion donacion, Administrador administrador);
}
