package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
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
import java.util.function.DoublePredicate;
import java.util.function.Function;

@Repository
@Data
public class DonacionRepository implements JpaRepository <Donacion, UUID> {
    @NonNull List<Donacion> donacionesHechas = new ArrayList<>();

    public List<Donacion> obtenerDonaciones(){
        return donacionesHechas;
    }

    public Donacion guardarDonacion (Donacion donacion){
        donacionesHechas.add(donacion);
        return donacion;
    }

    public Donacion modificarDonacion (Donacion donacion){
        Donacion donacionAModificar = eliminarDonacion(donacion.getIdDonacion());
        donacion.setDescripcionGeneral(donacionAModificar.getDescripcionGeneral());
        donacionesHechas.add(donacion);
        return donacion;
    }

    public Donacion eliminarDonacion(UUID idDonacion){
        Donacion donacionAEliminar = buscarDonacionPorId(idDonacion);
        donacionesHechas.remove(donacionAEliminar);
        return donacionAEliminar;
    }

    public Donacion buscarDonacionPorId(UUID idDonacion) {
        return donacionesHechas.stream()
                .filter(donacion -> donacion.getIdDonacion().equals(idDonacion))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La donación no fue encontrada"));
    }

    @Override
    public void flush() {

    }

    @Override
    public <S extends Donacion> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends Donacion> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<Donacion> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> uuids) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public Donacion getOne(UUID uuid) {
        return null;
    }

    @Override
    public Donacion getById(UUID uuid) {
        return null;
    }

    @Override
    public Donacion getReferenceById(UUID uuid) {
        return null;
    }

    @Override
    public <S extends Donacion> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends Donacion> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends Donacion> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends Donacion> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends Donacion> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends Donacion> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends Donacion, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends Donacion> S save(S entity) {
        return null;
    }

    @Override
    public <S extends Donacion> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<Donacion> findById(UUID uuid) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(UUID uuid) {
        return false;
    }

    @Override
    public List<Donacion> findAll() {
        return List.of();
    }

    @Override
    public List<Donacion> findAllById(Iterable<UUID> uuids) {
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
    public void delete(Donacion entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> uuids) {

    }

    @Override
    public void deleteAll(Iterable<? extends Donacion> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<Donacion> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<Donacion> findAll(Pageable pageable) {
        return null;
    }
}
