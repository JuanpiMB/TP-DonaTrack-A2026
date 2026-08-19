package ar.edu.utn.frba.dds.logistica.requests;

import java.util.List;

public record ConfirmarEntregaRequest(
        List<String> fotos
) {
}