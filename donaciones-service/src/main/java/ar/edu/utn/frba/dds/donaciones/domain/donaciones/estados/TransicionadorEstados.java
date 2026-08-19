package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import org.apache.coyote.BadRequestException;

public class TransicionadorEstados {
    public void transicionarEstados(DonacionResultante donacionResultante, EstadoDonacion estadoNuevo) throws BadRequestException {
        if(!(estadoNuevo instanceof EstadoDonacion)){
            throw new BadRequestException("El estado no existe");
        }
        donacionResultante.setEstado(estadoNuevo);
    }
}
