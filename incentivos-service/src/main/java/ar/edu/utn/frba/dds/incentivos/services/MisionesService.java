package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoCategoria;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.MisionRepository;
import jakarta.transaction.Transactional;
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

    @Transactional
    public List<MisionCumplida> evaluarMisiones(
            DonacionAsignadaEventoDTO evento
    ) {
        validarEvento(evento);

        UUID donanteId = evento.getDonanteId();

        ProgresoMision progreso = obtenerOCrearProgresoActivo(donanteId);

        progreso.getMision().evaluarConDonacion(
                evento,
                progreso
        );

        if (!progreso.estaCompletada()) {
            misionRepository.guardarProgreso(progreso);
            return List.of();
        }

        Mision misionCompletada = progreso.getMision();

        MisionCumplida cumplida = new MisionCumplida(
                misionCompletada,
                donanteId
        );

        registrarMisionCumplida(
                cumplida,
                evento.getDestinatario()
        );

        insigniasService.otorgarInsignia(
                donanteId,
                evento.getDestinatario().getNombre(),
                evento.getHandleBluesky(),
                misionCompletada.getInsignia(),
                true
        );

        misionRepository.removerProgreso(progreso);

        desbloquearSiguienteMisionOAscender(
                donanteId,
                misionCompletada,
                evento.getDestinatario()
        );

        return List.of(cumplida);
    }

    private ProgresoMision obtenerOCrearProgresoActivo(UUID donanteId) {

        Optional<ProgresoMision> progresoExistente =
                misionRepository.obtenerProgresoDeDonante(donanteId);

        if (progresoExistente.isPresent()) {
            return progresoExistente.get();
        }

        ProgresoCategoria progresoCategoria =
                obtenerOCrearProgresoCategoria(donanteId);

        Mision primeraMision = misionRepository
                .obtenerPrimeraMision(
                        progresoCategoria.getCategoriaActual()
                )
                .orElseThrow(() -> new IllegalStateException(
                        "La categoría "
                                + progresoCategoria.getCategoriaActual().getNombre()
                                + " no tiene misiones configuradas"
                ));

        ProgresoMision nuevoProgreso = new ProgresoMision(
                primeraMision,
                donanteId
        );

        misionRepository.guardarProgreso(nuevoProgreso);

        return nuevoProgreso;
    }

    private ProgresoCategoria obtenerOCrearProgresoCategoria(
            UUID donanteId
    ) {

        Optional<ProgresoCategoria> progresoExistente =
                misionRepository.obtenerProgresoCategoria(donanteId);

        if (progresoExistente.isPresent()) {
            return progresoExistente.get();
        }

        Categoria categoriaInicial = misionRepository
                .obtenerCategoriaInicial()
                .orElseThrow(() -> new IllegalStateException(
                        "No existen categorías de incentivos configuradas"
                ));

        ProgresoCategoria nuevoProgresoCategoria =
                new ProgresoCategoria(
                        donanteId,
                        categoriaInicial
                );

        misionRepository.guardarProgresoCategoria(
                nuevoProgresoCategoria
        );

        return nuevoProgresoCategoria;
    }

    private void desbloquearSiguienteMisionOAscender(
            UUID donanteId,
            Mision misionCompletada,
            DestinatarioNotificacionDTO destinatario
    ) {

        Optional<Mision> siguienteMision =
                misionRepository.obtenerMisionSiguiente(
                        misionCompletada
                );

        if (siguienteMision.isPresent()) {

            ProgresoMision nuevoProgreso = new ProgresoMision(
                    siguienteMision.get(),
                    donanteId
            );

            misionRepository.guardarProgreso(nuevoProgreso);

            return;
        }

        ascenderCategoria(
                donanteId,
                misionCompletada.getCategoria(),
                destinatario
        );
    }

    private void ascenderCategoria(
            UUID donanteId,
            Categoria categoriaActual,
            DestinatarioNotificacionDTO destinatario
    ) {

        Optional<Categoria> siguienteCategoria =
                misionRepository.obtenerCategoriaSiguiente(
                        categoriaActual
                );

        if (siguienteCategoria.isEmpty()) {
            return;
        }

        Categoria nuevaCategoria = siguienteCategoria.get();

        ProgresoCategoria progresoCategoria =
                misionRepository.obtenerProgresoCategoria(donanteId)
                        .orElseThrow(() -> new IllegalStateException(
                                "No existe progreso de categoría para el donante "
                                        + donanteId
                        ));

        progresoCategoria.setCategoriaActual(nuevaCategoria);

        misionRepository.guardarProgresoCategoria(
                progresoCategoria
        );

        publicarCambioCategoria(
                destinatario,
                nuevaCategoria
        );

        Mision primeraMisionNuevaCategoria =
                misionRepository
                        .obtenerPrimeraMision(nuevaCategoria)
                        .orElseThrow(() -> new IllegalStateException(
                                "La categoría "
                                        + nuevaCategoria.getNombre()
                                        + " no tiene misiones configuradas"
                        ));

        ProgresoMision nuevoProgreso = new ProgresoMision(
                primeraMisionNuevaCategoria,
                donanteId
        );

        misionRepository.guardarProgreso(nuevoProgreso);
    }

    private void publicarCambioCategoria(
            DestinatarioNotificacionDTO destinatario,
            Categoria nuevaCategoria
    ) {

        EventoNotificacionDTO evento =
                new EventoNotificacionDTO(
                        "categoria.cambiada",
                        destinatario
                );

        evento.agregarDato(
                "categoria",
                nuevaCategoria.getNombre()
        );

        publicadorEventos.publicarEventoDeIncentivos(
                "categoria.cambiada",
                evento
        );
    }

    public Optional<MetricasDonante> obtenerMetricas(UUID donanteId) {
        validarDonanteId(donanteId);

        return misionRepository.obtenerMetricasDeDonante(donanteId);
    }

    private void validarEvento(DonacionAsignadaEventoDTO evento) {

        if (evento == null) {
            throw new IllegalArgumentException(
                    "El evento de donación no puede ser null"
            );
        }

        validarDonanteId(evento.getDonanteId());

        if (evento.getDestinatario() == null) {
            throw new IllegalArgumentException(
                    "El evento debe contener un destinatario"
            );
        }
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