package ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TransicionadorEstados {

    private static final Map<EstadoDonacion, Set<EstadoDonacion>> TRANSICIONES_VALIDAS =
            new EnumMap<>(EstadoDonacion.class);

    static {
        TRANSICIONES_VALIDAS.put(EstadoDonacion.EN_DEPOSITO,
                EnumSet.of(EstadoDonacion.ASIGNACION_REALIZADA, EstadoDonacion.VENCIDA));

        TRANSICIONES_VALIDAS.put(EstadoDonacion.ASIGNACION_REALIZADA,
                EnumSet.of(EstadoDonacion.LISTA_PARA_ENTREGAR, EstadoDonacion.VENCIDA));

        TRANSICIONES_VALIDAS.put(EstadoDonacion.LISTA_PARA_ENTREGAR,
                EnumSet.of(EstadoDonacion.EN_TRASLADO));

        TRANSICIONES_VALIDAS.put(EstadoDonacion.EN_TRASLADO,
                EnumSet.of(EstadoDonacion.ENTREGADA, EstadoDonacion.ENTREGA_FALLIDA));

        TRANSICIONES_VALIDAS.put(EstadoDonacion.ENTREGA_FALLIDA,
                EnumSet.of(EstadoDonacion.EN_DEPOSITO));

        TRANSICIONES_VALIDAS.put(EstadoDonacion.ENTREGADA, EnumSet.noneOf(EstadoDonacion.class));

        TRANSICIONES_VALIDAS.put(EstadoDonacion.VENCIDA, EnumSet.noneOf(EstadoDonacion.class));
    }

    private TransicionadorEstados() {
    }

    public static void transicionar(DonacionResultante resultante, EstadoDonacion nuevoEstado, UUID idUsuario, String motivo) {EstadoDonacion estadoAnterior = resultante.getEstado();

        if (!esTransicionValida(estadoAnterior, nuevoEstado)) {
            throw new TransicionInvalidaException(
                    estadoAnterior, nuevoEstado, transicionesPosiblesDesde(estadoAnterior));
        }

        resultante.setEstado(nuevoEstado);

        if (resultante.getHistorialEstados() == null) {
            resultante.setHistorialEstados(new ArrayList<>());
        }

        resultante.agregarEstadoAlHistorial(new HistorialEstados(estadoAnterior, nuevoEstado, new Date(), idUsuario, motivo));
    }

    public static boolean esTransicionValida(EstadoDonacion desde, EstadoDonacion hacia) {
        if (desde == null || hacia == null) {
            return false;
        }
        return transicionesPosiblesDesde(desde).contains(hacia);
    }

    public static Set<EstadoDonacion> transicionesPosiblesDesde(EstadoDonacion desde) {
        return Collections.unmodifiableSet(
                TRANSICIONES_VALIDAS.getOrDefault(desde, EnumSet.noneOf(EstadoDonacion.class)));
    }
}
