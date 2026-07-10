package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.eventos.PublicadorEventosDeNotificacion;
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
          Destinatario destinatario
  ) {
    misionRepository.guardarMisionCumplida(misionCumplida);

    EventoNotificacionDTO evento = new EventoNotificacionDTO(
            "mision.cumplida",
            destinatarioDesdeDominio(destinatario)
    );

    evento.agregarDato("mision", misionCumplida.getMision().getTitulo());

    publicadorEventos.publicarEventoDeIncentivos("mision.cumplida", evento);
  }

  public List<MisionCumplida> evaluarMisiones(
          Long donanteId,
          Destinatario destinatario,
          DonacionResultante donacion,
          String handleBluesky
  ) {
    List<MisionCumplida> cumplidas = new ArrayList<>();

    for (ProgresoMision progreso : misionRepository.obtenerProgresosActivosDeDonante(donanteId)) {
      progreso.getMision().evaluarConDonacion(donacion, progreso);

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

  private void verificarAscensoDeCategoria(Long donanteId, Destinatario destinatario) {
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
                  destinatarioDesdeDominio(destinatario)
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

  private DestinatarioNotificacionDTO destinatarioDesdeDominio(Destinatario destinatario) {
    if (destinatario == null || destinatario.getContactoPreferido() == null) {
      throw new IllegalArgumentException("El destinatario no tiene contacto preferido");
    }

    Contacto contactoPreferido = destinatario.getContactoPreferido();
    TipoContacto tipo = contactoPreferido.getTipo();
    String contacto = contactoPreferido.getContacto();

    return new DestinatarioNotificacionDTO(
            destinatario.getNombre(),
            TipoContacto.EMAIL.equals(tipo) ? contacto : null,
            TipoContacto.SMS.equals(tipo) ? contacto : null,
            TipoContacto.WHATSAPP.equals(tipo) ? contacto : null,
            tipo.name()
    );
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