package ar.edu.utn.frba.dds.donaciones.domain.necesidades;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;

import java.util.List;

public class NecesidadRecurrente extends Necesidad {

    private Periodo periodoASatisfacer;

    //---------------------- CONSTRUCTOR ------------------------

    public NecesidadRecurrente(List<ItemDonacion> bienesPedidos) {
        super(bienesPedidos);
    }

    //------------------------------------- GETTERS Y SETTERS ---------------------------

    public Periodo getPeriodoASatisfacer() {
        return periodoASatisfacer;
    }

    public void setPeriodoASatisfacer(Periodo periodoASatisfacer) {
        this.periodoASatisfacer = periodoASatisfacer;
    }

    //----------------------------- METODOS ------------------------------

    @Override
    public boolean estaSatisfecha(){
        //TODO
        return true;
    }
}
