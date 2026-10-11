package ar.edu.utn.frba.dds.webclient.dto.views.donante;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResumenDonacionesVista {
	private int total;
	private String desde;
	private long entidadesAyudadas; // son solo las que lo RECIBIERON ("CONFIRMADAS")
	private int mostrando; // las donaciones que quedan una vez que se usa un filtro
	private long enCurso; // de las mostrando: cuantas van en camino hacia una entidad
}
