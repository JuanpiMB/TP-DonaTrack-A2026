package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Controller
@PreAuthorize("hasAnyRole('ADMIN', 'DONANTE')")
public class DonacionGraphqlController {
    private final DonacionService donacionService;

    public DonacionGraphqlController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    public record FiltroDonacionesInput(
            UUID donanteId,
            EstadoDonacion estado,
            String subcategoria,
            String descripcionBien,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) {}

    @QueryMapping
    public List<Donacion> donaciones(@Argument FiltroDonacionesInput filtro, Authentication authentication){
        UUID donanteEfectivo = resolverDonantePermitido(filtro, authentication);
        List<Donacion> todas = donacionService.obtenerDonaciones();

        return todas.stream()
                .filter(d -> coincideDonante(d, donanteEfectivo))
                .filter(d -> filtro == null || coincideFechaDesde(d, filtro.fechaDesde()))
                .filter(d -> filtro == null || coincideFechaHasta(d, filtro.fechaHasta()))
                .filter(d -> filtro == null || coincideEstado(d, filtro.estado()))
                .filter(d -> filtro == null || coincideSubcategoria(d, filtro.subcategoria()))
                .filter(d -> filtro == null || coincideDescripcionBien(d, filtro.descripcionBien()))
                .toList();
    }

    @QueryMapping
    public Donacion donacionPorId(@Argument UUID id, Authentication authentication){
        Donacion donacion = donacionService.buscarDonacionPorId(id);

        if(!esAdmin(authentication)){
            UUID idDonanteAutenticado = extraerIdDominio(authentication);
            UUID idDuenio = donacion.getDonanteAsociado() != null
                    ? donacion.getDonanteAsociado().getId()
                    : null;

            if(!idDonanteAutenticado.equals(idDuenio)){
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No puede acceder a donaciones de otro donante"
                );
            }
        }
        return donacion;
    }

    private UUID resolverDonantePermitido(FiltroDonacionesInput filtro, Authentication authentication){

        if (esAdmin(authentication)){
            return filtro != null ? filtro.donanteId() : null;
        }

        UUID idDonanteAutenticado = extraerIdDominio(authentication);

        if (filtro != null && filtro.donanteId() != null && !filtro.donanteId().equals(idDonanteAutenticado)){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No puede consultar a donaciones de otro donante"
            );
        }
        return idDonanteAutenticado;
    }

    private boolean esAdmin(Authentication authentication){
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private UUID extraerIdDominio(Authentication authentication){
        Object detalle = authentication != null ? authentication.getDetails() : null;

        if(!(detalle instanceof String idDominio) || idDominio.isBlank()){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No se pudo identificar al donante autenticado"
            );
        }
        try{
            return UUID.fromString(idDominio);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El identificador del donante no es válido"
            );
        }
    }

    /*@SchemaMapping(typeNme = "IdDonanteAsociado", field = "id")
    public UUID idDonanteAsociado(Donacion donacion){
        return donacion.getDonanteAsociado().getId();
    }*/

    @SchemaMapping(typeName = "Donacion", field = "id")
    public UUID idDonacion(Donacion donacion){
        return donacion.getIdDonacion();
    }

    @SchemaMapping(typeName = "DonacionResultante", field = "id")
    public UUID idDonacionResultante(DonacionResultante resultante){
        return resultante.getId_donacion_resultante();
    }

    @SchemaMapping(typeName = "BienADonar", field = "id")
    public UUID idBienADonar(BienADonar bienADonar) {
        return bienADonar.getId_bien_a_donar();
    }

    @SchemaMapping(typeName = "Subcategoria", field = "id")
    public UUID idSubcategoria(Subcategoria subcategoria) {
        return subcategoria.getId_subcategoria();
    }

    private boolean coincideFechaDesde(Donacion donacion, LocalDate desde) {
        return desde == null || !donacion.getFechaDonacion().isBefore(desde);
    }

    private boolean coincideFechaHasta(Donacion donacion, LocalDate hasta) {
        return hasta == null || !donacion.getFechaDonacion().isAfter(hasta);
    }

    private boolean coincideEstado(Donacion donacion, EstadoDonacion estado) {
        if (estado == null) {
            return true;
        }
        return donacion.getDonacionesResultantes().stream()
                .anyMatch(r -> r.getEstado() == estado);
    }

    private boolean coincideSubcategoria(Donacion donacion, String subcategoria) {
        if (subcategoria == null || subcategoria.isBlank()) {
            return true;
        }
        String buscado = subcategoria.toLowerCase(Locale.ROOT);
        return donacion.getBienesDonados().stream()
                .anyMatch(item -> item.getBien().getSubcategoria().getNombre()
                        .toLowerCase(Locale.ROOT).contains(buscado));
    }

    private boolean coincideDescripcionBien(Donacion donacion, String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return true;
        }
        String buscado = descripcion.toLowerCase(Locale.ROOT);
        return donacion.getBienesDonados().stream()
                .anyMatch(item -> item.getBien().getDescripcion()
                        .toLowerCase(Locale.ROOT).contains(buscado));
    }

    private boolean coincideDonante(Donacion donacion, UUID donanteId) {
        return donanteId == null
                || (donacion.getDonanteAsociado() != null
                && donanteId.equals(donacion.getDonanteAsociado().getId()));
    }

}