package ar.edu.utn.frba.dds.webclient.dto.views.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EstadoDonacionVista {
    
    EN_DEPOSITO("En depósito", "badge_estado_deposito"),
    ASIGNACION_REALIZADA("Asignación realizada", "badge_estado_asignada"),
    LISTA_PARA_ENTREGAR("Lista para entregar", "badge_estado_lista"),
    EN_TRASLADO("En traslado", "badge_estado_traslado"),
    ENTREGADA("Entregada", "badge_estado_entregada"),
    ENTREGA_FALLIDA("Entrega fallida", "badge_estado_fallida"),
    VENCIDA("Vencida", "badge_estado_vencida");

    private final String texto;
    private final String claseCss;
}
