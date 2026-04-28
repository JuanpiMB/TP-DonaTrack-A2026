package ar.edu.utn.frba.dds.donaciones.models.entities.necesidades;
import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.itemDonacion;
import ar.edu.utn.frba.dds.donaciones.models.entities.enums.Periodo;

import java.util.List;

public class NecesidadRecurrente extends Necesidad {

    private Periodo periodoASatisfacer;

    //---------------------- CONSTRUCTOR ------------------------

    public NecesidadRecurrente(List<itemDonacion> bienesPedidos) {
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
