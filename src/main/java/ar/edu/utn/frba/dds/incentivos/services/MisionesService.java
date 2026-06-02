package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.dds.incentivos.models.entities.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.models.entities.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.models.entities.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MisionesService {

  private final MisionRepository misionRepository;
  private final NotificacionService notificacionService;
  private final InsigniasService insigniasService;

  public List<MisionCumplida> obtenerMisionesCompletadas(Long donanteId) {
    validarDonanteId(donanteId);
    return misionRepository.obtenerMisionesCompletadasDeDonante(donanteId);
  }

  public Optional<ProgresoMision> obtenerMisionActiva(Long donanteId) {
    validarDonanteId(donanteId);
    return misionRepository.obtenerProgresoDeDonante(donanteId);
  }

  public void registrarMisionCumplida(MisionCumplida misionCumplida) {
    misionRepository.guardarMisionCumplida(misionCumplida);
  }

  public void registrarProgreso(ProgresoMision progreso) {
    misionRepository.guardarProgreso(progreso);
  }

  public void registrarMisionCumplida(MisionCumplida misionCumplida, Destinatario destinatario) {
    misionRepository.guardarMisionCumplida(misionCumplida);
    notificacionService.procesarYEnviar(
            destinatario,
            destinatario.getContactoPreferido().getTipo(),
            "mision.cumplida",
            Map.of("mision", misionCumplida.getMision().getTitulo())
    );
  }

  public List<MisionCumplida> evaluarMisiones(Long donanteId, Destinatario destinatario, DonacionResultante donacion, String handleBluesky) {
    List<MisionCumplida> cumplidas = new ArrayList<>();
    for (ProgresoMision progreso : misionRepository.obtenerProgresosActivosDeDonante(donanteId)) {
      progreso.getMision().evaluarConDonacion(donacion, progreso);
      if (progreso.estaCompletada()) {
        MisionCumplida cumplida = new MisionCumplida(progreso.getMision(), donanteId);
        registrarMisionCumplida(cumplida, destinatario);
        insigniasService.otorgarInsignia(
                String.valueOf(donanteId), destinatario.getNombre(), handleBluesky,
                progreso.getMision().getInsignia(), true);
        misionRepository.removerProgreso(progreso);
        cumplidas.add(cumplida);
      }
    }
    if (!cumplidas.isEmpty()) {
      verificarAscensoDeCategoria(donanteId, destinatario);
    }
    return cumplidas;
  }

  // Si el donante completó todas las misiones de su categoría actual, asciende y se le notifica.
  private void verificarAscensoDeCategoria(Long donanteId, Destinatario destinatario) {
    misionRepository.obtenerProgresoCategoria(donanteId).ifPresent(progresoCategoria -> {
      Categoria actual = progresoCategoria.getCategoriaActual();
      long cumplidasEnCategoria = misionRepository.obtenerMisionesCompletadasDeDonante(donanteId).stream()
          .filter(mc -> mc.getMision().getCategoria().getNivel().equals(actual.getNivel()))
          .count();
      if (cumplidasEnCategoria >= actual.getListaMisiones().size()) {
        misionRepository.obtenerCategoriaSiguiente(actual).ifPresent(siguiente -> {
          progresoCategoria.setCategoriaActual(siguiente);
          notificacionService.procesarYEnviar(
              destinatario, destinatario.getContactoPreferido().getTipo(),
              "categoria.cambiada", Map.of("categoria", siguiente.getNombre()));
        });
      }
    });
  }

  public Optional<MetricasDonante> obtenerMetricas(Long donanteId) {
    validarDonanteId(donanteId);
    return misionRepository.obtenerMetricasDeDonante(donanteId);
  }

  private void validarDonanteId(Long donanteId) {
    if (donanteId == null || donanteId <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante no puede estar vacío");
    }
  }

}