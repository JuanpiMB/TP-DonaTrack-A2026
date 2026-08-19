package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MisionesService {

  private final MisionRepository misionRepository;
  private final PublicadorEventosDeNotificacion publicadorEventos;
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

  public void registrarMisionCumplida(
          MisionCumplida misionCumplida,
          DestinatarioNotificacionDTO destinatario
  ) {
    misionRepository.guardarMisionCumplida(misionCumplida);

    EventoNotificacionDTO evento = new EventoNotificacionDTO(
            "mision.cumplida",
            destinatario
    );

    evento.agregarDato("mision", misionCumplida.getMision().getTitulo());

    publicadorEventos.publicarEventoDeIncentivos("mision.cumplida", evento);
  }

  public List<MisionCumplida> evaluarMisiones(DonacionAsignadaEventoDTO evento) {
    Long donanteId = evento.getDonanteId();
    DestinatarioNotificacionDTO destinatario = evento.getDestinatario();
    String handleBluesky = evento.getHandleBluesky();

    List<MisionCumplida> cumplidas = new ArrayList<>();

    for (ProgresoMision progreso : misionRepository.obtenerProgresosActivosDeDonante(donanteId)) {
      progreso.getMision().evaluarConDonacion(evento, progreso);

      if (progreso.estaCompletada()) {
        MisionCumplida cumplida = new MisionCumplida(progreso.getMision(), donanteId);

        registrarMisionCumplida(cumplida, destinatario);

        insigniasService.otorgarInsignia(
                String.valueOf(donanteId),
                destinatario.getNombre(),
                handleBluesky,
                progreso.getMision().getInsignia(),
                true
        );

        misionRepository.removerProgreso(progreso);
        cumplidas.add(cumplida);
      }
    }

    if (!cumplidas.isEmpty()) {
      verificarAscensoDeCategoria(donanteId, destinatario);
    }

    return cumplidas;
  }

  private void verificarAscensoDeCategoria(Long donanteId, DestinatarioNotificacionDTO destinatario) {
    misionRepository.obtenerProgresoCategoria(donanteId).ifPresent(progresoCategoria -> {
      Categoria actual = progresoCategoria.getCategoriaActual();

      long cumplidasEnCategoria = misionRepository.obtenerMisionesCompletadasDeDonante(donanteId)
              .stream()
              .filter(mc -> mc.getMision().getCategoria().getNivel().equals(actual.getNivel()))
              .count();

      if (cumplidasEnCategoria >= actual.getListaMisiones().size()) {
        misionRepository.obtenerCategoriaSiguiente(actual).ifPresent(siguiente -> {
          progresoCategoria.setCategoriaActual(siguiente);

          EventoNotificacionDTO evento = new EventoNotificacionDTO(
                  "categoria.cambiada",
                  destinatario
          );

          evento.agregarDato("categoria", siguiente.getNombre());

          publicadorEventos.publicarEventoDeIncentivos("categoria.cambiada", evento);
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
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "El id del donante no puede estar vacío"
      );
    }
  }
}