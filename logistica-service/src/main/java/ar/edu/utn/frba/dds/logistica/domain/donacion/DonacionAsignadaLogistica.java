package ar.edu.utn.frba.dds.logistica.domain.donacion;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoPlanificacionDonacion;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Indexed;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Sin setters: el estado solo cambia por las transiciones de abajo
@Getter
@NoArgsConstructor
@Entity("donacion_asignada")
public class DonacionAsignadaLogistica {

    // El id de Donaciones como @Id: un evento repetido pisa el documento en lugar de duplicarlo
    @Id
    private UUID idDonacionResultante;
    private String descripcionBien;
    private Integer cantidad;
    private Double pesoTotalKg;
    private Double volumenTotalM3;
    private UUID entidadId;
    private String entidadRazonSocial;
    private String direccionEntidad;
    private Double latitudEntidad;
    private Double longitudEntidad;
    private ContactoNotificacion contactoEntidad;
    private UUID donanteId;
    private ContactoNotificacion contactoDonante;

    @Indexed
    private EstadoPlanificacionDonacion estado;

    public DonacionAsignadaLogistica(
            UUID idDonacionResultante,
            String descripcionBien,
            Integer cantidad,
            Double pesoTotalKg,
            Double volumenTotalM3,
            UUID entidadId,
            String entidadRazonSocial,
            String direccionEntidad,
            Double latitudEntidad,
            Double longitudEntidad,
            DestinatarioNotificacionDTO entidadDestinatario,
            UUID donanteId,
            DestinatarioNotificacionDTO donanteDestinatario
    ) {
        this.idDonacionResultante = idDonacionResultante;
        this.descripcionBien = descripcionBien;
        this.cantidad = cantidad;
        this.pesoTotalKg = pesoTotalKg;
        this.volumenTotalM3 = volumenTotalM3;
        this.entidadId = entidadId;
        this.entidadRazonSocial = entidadRazonSocial;
        this.direccionEntidad = direccionEntidad;
        this.latitudEntidad = latitudEntidad;
        this.longitudEntidad = longitudEntidad;
        this.contactoEntidad = ContactoNotificacion.desde(entidadDestinatario);
        this.donanteId = donanteId;
        this.contactoDonante = ContactoNotificacion.desde(donanteDestinatario);
        this.estado = EstadoPlanificacionDonacion.PENDIENTE;
    }

    public DestinatarioNotificacionDTO getEntidadDestinatario() {
        return contactoEntidad == null ? null : contactoEntidad.aDestinatario();
    }

    public DestinatarioNotificacionDTO getDonanteDestinatario() {
        return contactoDonante == null ? null : contactoDonante.aDestinatario();
    }

    public boolean estaPendiente() {
        return estado == EstadoPlanificacionDonacion.PENDIENTE;
    }

    public boolean estaEnPlanificacion() {
        return estado == EstadoPlanificacionDonacion.EN_PLANIFICACION;
    }

    // El planificador externo necesita ubicación de destino, peso y volumen
    public boolean tieneDatosParaRutear() {
        return latitudEntidad != null && longitudEntidad != null
                && pesoTotalKg != null && volumenTotalM3 != null;
    }

    public void enviarAPlanificacion() {
        transicionar(EstadoPlanificacionDonacion.PENDIENTE, EstadoPlanificacionDonacion.EN_PLANIFICACION);
    }

    public void marcarRuteada() {
        transicionar(EstadoPlanificacionDonacion.EN_PLANIFICACION, EstadoPlanificacionDonacion.RUTEADA);
    }

    // Callback fallido o donación en unassignedDeliveries: vuelve a entrar en la próxima corrida
    public void volverAPendiente() {
        transicionar(EstadoPlanificacionDonacion.EN_PLANIFICACION, EstadoPlanificacionDonacion.PENDIENTE);
    }

    private void transicionar(EstadoPlanificacionDonacion esperado, EstadoPlanificacionDonacion nuevo) {
        if (estado != esperado) {
            throw new IllegalStateException("La donación " + idDonacionResultante
                    + " no puede pasar de " + estado + " a " + nuevo);
        }
        this.estado = nuevo;
    }

    public void replanificar(){
        transicionar(EstadoPlanificacionDonacion.RUTEADA, EstadoPlanificacionDonacion.PENDIENTE);
    }
}
