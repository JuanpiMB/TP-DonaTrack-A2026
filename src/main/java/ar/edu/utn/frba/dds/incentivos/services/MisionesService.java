package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.models.entities.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.models.entities.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.models.entities.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MisionesService {

  private final MisionRepository misionRepository;

  public List<MisionCumplida> obtenerMisionesCompletadas(String donanteId) {
    validarDonanteId(donanteId);
    return misionRepository.obtenerMisionesCompletadasDeDonante(donanteId);
  }

  public Optional<ProgresoMision> obtenerMisionActiva(String donanteId) {
    validarDonanteId(donanteId);
    return misionRepository.obtenerProgresoDeDonante(donanteId);
  }

  public void registrarMisionCumplida(MisionCumplida misionCumplida) {
    misionRepository.guardarMisionCumplida(misionCumplida);
  }

  public void registrarProgreso(ProgresoMision progreso) {
    misionRepository.guardarProgreso(progreso);
  }

  public Optional<MetricasDonante> obtenerMetricas(String donanteId) {
    validarDonanteId(donanteId);
    return misionRepository.obtenerMetricasDeDonante(donanteId);
  }

  private void validarDonanteId(String donanteId) {
    if (donanteId == null || donanteId.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante no puede estar vacío");
    }
  }

}