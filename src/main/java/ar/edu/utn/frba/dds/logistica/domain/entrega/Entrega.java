package ar.edu.utn.frba.dds.logistica.domain.entrega;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class Entrega {
    @NonNull EstadoEntrega estadoEntrega;
    @NonNull String direccionEntrega;
    @NonNull LocalDateTime fechaEntrega;
    String justificacion;
    List<String> fotos;
    @NonNull Integer orden;
    @NonNull List<Long> idsDonacionesResultantes;
    @NonNull Long idCamion;
    @NonNull Long idEntidadBeneficiaria;
    @NonNull List<HistorialEstadoEntrega> historial;


    public void confimarRecepcion(List<String> fotos){
        //TODO
    }

    public void marcarNoRecibidad(String justificacion){
        //TODO
    }
    public void volverAPendiente(){
        //TODO
    }

    public void iniciarTraslado(){
        //TODO
    }


}
