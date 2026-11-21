package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;

import java.util.Date;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class TransicionadorEstados {

    private static final Map<EstadoDonacion, Set<EstadoDonacion>> TRANSICIONES_PERMITIDAS =
            new EnumMap<>(EstadoDonacion.class);

    private static final Set<EstadoDonacion> REQUIEREN_MOTIVO =
            EnumSet.of(EstadoDonacion.ENTREGA_FALLIDA, EstadoDonacion.VENCIDA);

    static {
        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.EN_DEPOSITO,
                EnumSet.of(EstadoDonacion.ASIGNACION_REALIZADA, EstadoDonacion.VENCIDA));

        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.ASIGNACION_REALIZADA,
                EnumSet.of(EstadoDonacion.LISTA_PARA_ENTREGAR));

        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.LISTA_PARA_ENTREGAR,
                EnumSet.of(EstadoDonacion.EN_TRASLADO));

        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.EN_TRASLADO,
                EnumSet.of(EstadoDonacion.ENTREGADA, EstadoDonacion.ENTREGA_FALLIDA));

        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.ENTREGA_FALLIDA,
                EnumSet.of(EstadoDonacion.EN_DEPOSITO, EstadoDonacion.LISTA_PARA_ENTREGAR));

        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.ENTREGADA,
                EnumSet.noneOf(EstadoDonacion.class));

        TRANSICIONES_PERMITIDAS.put(EstadoDonacion.VENCIDA,
                EnumSet.noneOf(EstadoDonacion.class));
    }

    public boolean transicionar(DonacionResultante donacionResultante, EstadoDonacion estadoNuevo, UUID idUsuario, String motivo) {

        validarArgumentos(donacionResultante, estadoNuevo);

        EstadoDonacion estadoActual = donacionResultante.getEstado();

        if (estadoActual == estadoNuevo) {
            return false;
        }

        if (!esTransicionPermitida(estadoActual, estadoNuevo)) {
            throw new TransicionInvalidaException(
                    estadoActual, estadoNuevo, transicionesPosiblesDesde(estadoActual));
        }

        if (REQUIEREN_MOTIVO.contains(estadoNuevo) && esVacio(motivo)) {
            throw new TransicionInvalidaException(
                    "El estado " + estadoNuevo + " requiere registrar una justificación");
        }

        donacionResultante.setEstado(estadoNuevo);
        donacionResultante.agregarEstadoAlHistorial(
                new HistorialEstados(estadoActual, estadoNuevo, new Date(), idUsuario, motivo));

        return true;
    }

    public boolean esTransicionPermitida(EstadoDonacion desde, EstadoDonacion hacia) {
        return TRANSICIONES_PERMITIDAS
                .getOrDefault(desde, EnumSet.noneOf(EstadoDonacion.class))
                .contains(hacia);
    }

    public Set<EstadoDonacion> transicionesPosiblesDesde(EstadoDonacion estado) {
        return EnumSet.copyOf(
                TRANSICIONES_PERMITIDAS.getOrDefault(estado, EnumSet.noneOf(EstadoDonacion.class)));
    }

    private void validarArgumentos(DonacionResultante donacionResultante, EstadoDonacion estadoNuevo) {
        if (donacionResultante == null) {
            throw new TransicionInvalidaException("La donación resultante no puede ser nula");
        }
        if (estadoNuevo == null) {
            throw new TransicionInvalidaException("El estado destino no puede ser nulo");
        }
        if (donacionResultante.getEstado() == null) {
            throw new TransicionInvalidaException(
                    "La donación resultante no tiene un estado actual registrado");
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
