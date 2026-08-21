package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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

  public List<MisionCumplida> obtenerMisionesCompletadas(UUID donanteId) {
    validarDonanteId(donanteId);

    return misionRepository.obtenerMisionesCompletadasDeDonante(donanteId);
  }

  public Optional<ProgresoMision> obtenerMisionActiva(UUID donanteId) {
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

    evento.agregarDato(
            "mision",
            misionCumplida.getMision().getTitulo()
    );

    publicadorEventos.publicarEventoDeIncentivos(
            "mision.cumplida",
            evento
    );
  }

  public List<MisionCumplida> evaluarMisiones(
          DonacionAsignadaEventoDTO evento
  ) {
    UUID donanteId = evento.getDonanteId();
    DestinatarioNotificacionDTO destinatario = evento.getDestinatario();
    String handleBluesky = evento.getHandleBluesky();

    validarDonanteId(donanteId);

    List<MisionCumplida> cumplidas = new ArrayList<>();

    for (ProgresoMision progreso :
            misionRepository.obtenerProgresosActivosDeDonante(donanteId)) {

      progreso.getMision().evaluarConDonacion(
              evento,
              progreso
      );

      if (progreso.estaCompletada()) {

        MisionCumplida cumplida = new MisionCumplida(
                progreso.getMision(),
                donanteId
        );

        registrarMisionCumplida(
                cumplida,
                destinatario
        );

        insigniasService.otorgarInsignia(
                donanteId,
                destinatario.getNombre(),
                handleBluesky,
                progreso.getMision().getInsignia(),
                true
        );

        misionRepository.removerProgreso(progreso);

        cumplidas.add(cumplida);

      } else {

        misionRepository.guardarProgreso(progreso);
      }
    }

    if (!cumplidas.isEmpty()) {
      verificarAscensoDeCategoria(
              donanteId,
              destinatario
      );
    }

    return cumplidas;
  }

  private void verificarAscensoDeCategoria(
          UUID donanteId,
          DestinatarioNotificacionDTO destinatario
  ) {
    misionRepository.obtenerProgresoCategoria(donanteId)
            .ifPresent(progresoCategoria -> {

              Categoria actual =
                      progresoCategoria.getCategoriaActual();

              long cumplidasEnCategoria =
                      misionRepository
                              .obtenerMisionesCompletadasDeDonante(donanteId)
                              .stream()
                              .filter(mc ->
                                      mc.getMision()
                                              .getCategoria()
                                              .getNivel()
                                              .equals(actual.getNivel())
                              )
                              .count();

              if (
                      cumplidasEnCategoria
                              >= actual.getListaMisiones().size()
              ) {

                misionRepository
                        .obtenerCategoriaSiguiente(actual)
                        .ifPresent(siguiente -> {

                          progresoCategoria.setCategoriaActual(
                                  siguiente
                          );

                          misionRepository.guardarProgresoCategoria(
                                  progresoCategoria
                          );

                          EventoNotificacionDTO evento =
                                  new EventoNotificacionDTO(
                                          "categoria.cambiada",
                                          destinatario
                                  );

                          evento.agregarDato(
                                  "categoria",
                                  siguiente.getNombre()
                          );

                          publicadorEventos.publicarEventoDeIncentivos(
                                  "categoria.cambiada",
                                  evento
                          );
                        });
              }
            });
  }

  public Optional<MetricasDonante> obtenerMetricas(UUID donanteId) {
    validarDonanteId(donanteId);

    return misionRepository.obtenerMetricasDeDonante(donanteId);
  }

  private void validarDonanteId(UUID donanteId) {
    if (donanteId == null) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "El id del donante no puede estar vacío"
      );
    }
  }
}