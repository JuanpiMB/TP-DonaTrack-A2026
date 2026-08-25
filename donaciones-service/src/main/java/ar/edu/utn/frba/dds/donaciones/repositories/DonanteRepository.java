package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import io.micrometer.common.lang.NonNull;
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
public class DonanteRepository implements JpaRepository <Donante, UUID>{
/*
  public List<Donante> obtenerDonantes(){

  }

  public Donante guardarDonante(Donante donante){

  }

  public Donante obtenerDonantePorId(UUID id){

  }

  public Donante modificarDonante(Donante donante, Donante donanteNuevo){
    this.eliminarDonante(donante.getId());
    donanteNuevo.setUltimaDonacion(donante.getUltimaDonacion());
    return this.guardarDonante(donanteNuevo);
  }

  public Donante eliminarDonante(UUID id){

  }
  */

  @Override
  public void flush() {

  }

  @Override
  public <S extends Donante> S saveAndFlush(S entity) {
    return null;
  }

  @Override
  public <S extends Donante> List<S> saveAllAndFlush(Iterable<S> entities) {
    return List.of();
  }

  @Override
  public void deleteAllInBatch(Iterable<Donante> entities) {

  }

  @Override
  public void deleteAllByIdInBatch(Iterable<UUID> uuids) {

  }

  @Override
  public void deleteAllInBatch() {

  }

  @Override
  public Donante getOne(UUID uuid) {
    return null;
  }

  @Override
  public Donante getById(UUID uuid) {
    return null;
  }

  @Override
  public Donante getReferenceById(UUID uuid) {
    return null;
  }

  @Override
  public <S extends Donante> Optional<S> findOne(Example<S> example) {
    return Optional.empty();
  }

  @Override
  public <S extends Donante> List<S> findAll(Example<S> example) {
    return List.of();
  }

  @Override
  public <S extends Donante> List<S> findAll(Example<S> example, Sort sort) {
    return List.of();
  }

  @Override
  public <S extends Donante> Page<S> findAll(Example<S> example, Pageable pageable) {
    return null;
  }

  @Override
  public <S extends Donante> long count(Example<S> example) {
    return 0;
  }

  @Override
  public <S extends Donante> boolean exists(Example<S> example) {
    return false;
  }

  @Override
  public <S extends Donante, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
    return null;
  }

  @Override
  public <S extends Donante> S save(S entity) {
    return null;
  }

  @Override
  public <S extends Donante> List<S> saveAll(Iterable<S> entities) {
    return List.of();
  }

  @Override
  public Optional<Donante> findById(UUID uuid) {
    return Optional.empty();
  }

  @Override
  public boolean existsById(UUID uuid) {
    return false;
  }

  @Override
  public List<Donante> findAll() {
    return List.of();
  }

  @Override
  public List<Donante> findAllById(Iterable<UUID> uuids) {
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
  public void delete(Donante entity) {

  }

  @Override
  public void deleteAllById(Iterable<? extends UUID> uuids) {

  }

  @Override
  public void deleteAll(Iterable<? extends Donante> entities) {

  }

  @Override
  public void deleteAll() {

  }

  @Override
  public List<Donante> findAll(Sort sort) {
    return List.of();
  }

  @Override
  public Page<Donante> findAll(Pageable pageable) {
    return null;
  }
}
