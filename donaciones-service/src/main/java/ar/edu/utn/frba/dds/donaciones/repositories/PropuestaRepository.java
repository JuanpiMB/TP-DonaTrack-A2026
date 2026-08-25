package ar.edu.utn.frba.dds.donaciones.repositories;


import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import lombok.NonNull;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

@Repository
public class PropuestaRepository implements JpaRepository <PropuestaAsignacion, UUID> {
    @NonNull List<PropuestaAsignacion> propuestas = new ArrayList<>();
    private final AtomicLong contador = new AtomicLong(1);

    public List<PropuestaAsignacion> obtenerPropuestas(){
        return this.propuestas;
    }
    public PropuestaAsignacion obtenerPropuestaPorId(Long idPropuesta) {
        return this.propuestas.stream()
                .filter(p -> p.getIdPropuesta().equals(idPropuesta))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La propuesta de asignación no fue encontrada"));
    }

    public void añadirPropuestas(List<PropuestaAsignacion> nuevas){
        nuevas.forEach(p -> p.setIdPropuesta(contador.getAndIncrement()));
        this.propuestas.addAll(nuevas);
    }

    @Override
    public void flush() {

    }

    @Override
    public <S extends PropuestaAsignacion> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends PropuestaAsignacion> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<PropuestaAsignacion> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> uuids) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public PropuestaAsignacion getOne(UUID uuid) {
        return null;
    }

    @Override
    public PropuestaAsignacion getById(UUID uuid) {
        return null;
    }

    @Override
    public PropuestaAsignacion getReferenceById(UUID uuid) {
        return null;
    }

    @Override
    public <S extends PropuestaAsignacion> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends PropuestaAsignacion> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends PropuestaAsignacion> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends PropuestaAsignacion> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends PropuestaAsignacion> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends PropuestaAsignacion> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends PropuestaAsignacion, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends PropuestaAsignacion> S save(S entity) {
        return null;
    }

    @Override
    public <S extends PropuestaAsignacion> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<PropuestaAsignacion> findById(UUID uuid) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(UUID uuid) {
        return false;
    }

    @Override
    public List<PropuestaAsignacion> findAll() {
        return List.of();
    }

    @Override
    public List<PropuestaAsignacion> findAllById(Iterable<UUID> uuids) {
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
    public void delete(PropuestaAsignacion entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> uuids) {

    }

    @Override
    public void deleteAll(Iterable<? extends PropuestaAsignacion> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<PropuestaAsignacion> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<PropuestaAsignacion> findAll(Pageable pageable) {
        return null;
    }
}
