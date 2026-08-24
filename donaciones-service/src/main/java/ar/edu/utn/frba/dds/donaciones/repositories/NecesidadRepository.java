package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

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

@Repository
@Data
public class NecesidadRepository implements JpaRepository <Necesidad, UUID> {
	@NonNull List<Necesidad> necesidades = new ArrayList<>();

	public List<Necesidad> obtenerNecesidadesPorEntidad(UUID idEntidad){
		return necesidades.stream()
				.filter(n -> idEntidad.equals(n.getEntidad().getId_entidad_beneficiaria()))
				.toList();
	}

	public Necesidad buscarNecesidadPorId(UUID id){
		return necesidades.stream()
				.filter(n -> id.equals(n.getId_necesidad()))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La necesidad no fue encontrada"));
	}

	public  Necesidad guardarNecesidad(Necesidad necesidad){
		necesidades.add(necesidad);
		return necesidad;
	}

	public Necesidad modificarNecesidad(Necesidad necesidad){
		Necesidad necesidadAModificar = buscarNecesidadPorId(necesidad.getId_necesidad());
		necesidades.remove(necesidadAModificar);

		necesidades.add(necesidad);
		return necesidad;
	}

	public void eliminarNecesidad(UUID id){
		Necesidad necesidad = buscarNecesidadPorId(id);
		necesidades.remove(necesidad);
	}

	@Override
	public void flush() {

	}

	@Override
	public <S extends Necesidad> S saveAndFlush(S entity) {
		return null;
	}

	@Override
	public <S extends Necesidad> List<S> saveAllAndFlush(Iterable<S> entities) {
		return List.of();
	}

	@Override
	public void deleteAllInBatch(Iterable<Necesidad> entities) {

	}

	@Override
	public void deleteAllByIdInBatch(Iterable<UUID> uuids) {

	}

	@Override
	public void deleteAllInBatch() {

	}

	@Override
	public Necesidad getOne(UUID uuid) {
		return null;
	}

	@Override
	public Necesidad getById(UUID uuid) {
		return null;
	}

	@Override
	public Necesidad getReferenceById(UUID uuid) {
		return null;
	}

	@Override
	public <S extends Necesidad> Optional<S> findOne(Example<S> example) {
		return Optional.empty();
	}

	@Override
	public <S extends Necesidad> List<S> findAll(Example<S> example) {
		return List.of();
	}

	@Override
	public <S extends Necesidad> List<S> findAll(Example<S> example, Sort sort) {
		return List.of();
	}

	@Override
	public <S extends Necesidad> Page<S> findAll(Example<S> example, Pageable pageable) {
		return null;
	}

	@Override
	public <S extends Necesidad> long count(Example<S> example) {
		return 0;
	}

	@Override
	public <S extends Necesidad> boolean exists(Example<S> example) {
		return false;
	}

	@Override
	public <S extends Necesidad, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
		return null;
	}

	@Override
	public <S extends Necesidad> S save(S entity) {
		return null;
	}

	@Override
	public <S extends Necesidad> List<S> saveAll(Iterable<S> entities) {
		return List.of();
	}

	@Override
	public Optional<Necesidad> findById(UUID uuid) {
		return Optional.empty();
	}

	@Override
	public boolean existsById(UUID uuid) {
		return false;
	}

	@Override
	public List<Necesidad> findAll() {
		return List.of();
	}

	@Override
	public List<Necesidad> findAllById(Iterable<UUID> uuids) {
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
	public void delete(Necesidad entity) {

	}

	@Override
	public void deleteAllById(Iterable<? extends UUID> uuids) {

	}

	@Override
	public void deleteAll(Iterable<? extends Necesidad> entities) {

	}

	@Override
	public void deleteAll() {

	}

	@Override
	public List<Necesidad> findAll(Sort sort) {
		return List.of();
	}

	@Override
	public Page<Necesidad> findAll(Pageable pageable) {
		return null;
	}
}
