package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.services.EntidadBeneficiariaService;
import lombok.Data;
import lombok.NonNull;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Repository
@Data
public class EntidadBeneficiariaRepository implements JpaRepository <EntidadBeneficiaria, UUID> {

    @NonNull private List<EntidadBeneficiaria> entidades = new ArrayList<>();

    public List<EntidadBeneficiaria> obtenerEntidades() {
        return entidades;
    }

    public EntidadBeneficiaria guardarEntidad(EntidadBeneficiaria entidad) {
        entidades.add(entidad);
        return entidad;
    }

    public EntidadBeneficiaria buscarEntidadPorId(UUID idDonacion) {
        return entidades.stream()
                .filter(donacion -> donacion.getId_entidad_beneficiaria().equals(idDonacion))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La entidad beneficiaria no fue encontrada"));
    }

    public EntidadBeneficiaria modificarEntidad(EntidadBeneficiaria datos) {
        EntidadBeneficiaria entidad = buscarEntidadPorId(datos.getId_entidad_beneficiaria());
        entidad.setRazonSocial(datos.getRazonSocial());
        entidad.setDireccion(datos.getDireccion());
        return entidad;
    }

    public EntidadBeneficiaria eliminarEntidad (UUID idEntidad){
        EntidadBeneficiaria entidad = buscarEntidadPorId(idEntidad);
        entidades.remove(entidad);
        return entidad;
    }

    @Override
    public void flush() {

    }

    @Override
    public <S extends EntidadBeneficiaria> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends EntidadBeneficiaria> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<EntidadBeneficiaria> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> uuids) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public EntidadBeneficiaria getOne(UUID uuid) {
        return null;
    }

    @Override
    public EntidadBeneficiaria getById(UUID uuid) {
        return null;
    }

    @Override
    public EntidadBeneficiaria getReferenceById(UUID uuid) {
        return null;
    }

    @Override
    public <S extends EntidadBeneficiaria> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends EntidadBeneficiaria> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends EntidadBeneficiaria> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends EntidadBeneficiaria> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends EntidadBeneficiaria> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends EntidadBeneficiaria> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends EntidadBeneficiaria, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends EntidadBeneficiaria> S save(S entity) {
        return null;
    }

    @Override
    public <S extends EntidadBeneficiaria> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<EntidadBeneficiaria> findById(UUID uuid) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(UUID uuid) {
        return false;
    }

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return List.of();
    }

    @Override
    public List<EntidadBeneficiaria> findAllById(Iterable<UUID> uuids) {
        return List.of();
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void deleteById(UUID uuid) {

    }

    @Override
    public void delete(EntidadBeneficiaria entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> uuids) {

    }

    @Override
    public void deleteAll(Iterable<? extends EntidadBeneficiaria> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<EntidadBeneficiaria> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<EntidadBeneficiaria> findAll(Pageable pageable) {
        return null;
    }
}
