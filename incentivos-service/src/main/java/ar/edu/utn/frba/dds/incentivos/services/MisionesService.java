package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.incentivos.domain.donaciones.DonacionEvaluable;
import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import ar.edu.utn.frba.dds.incentivos.repositories.DonanteRepository;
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

    private static final boolean INSIGNIA_VISIBLE_AL_OBTENERSE = true;

    private final MisionRepository misionRepository;
    private final DonanteRepository donanteRepository;
    private final PublicadorEventosDeNotificacion publicadorEventos;
    private final InsigniasService insigniasService;

    public List<MisionCumplida> obtenerMisionesCompletadas(
            UUID donanteId
    ) {

        validarDonanteId(donanteId);

        return misionRepository
                .obtenerMisionesCompletadasDeDonante(
                        donanteId
                );
    }

    public Optional<ProgresoMision> obtenerMisionActiva(
            UUID donanteId
    ) {

        validarDonanteId(donanteId);

        return misionRepository
                .obtenerProgresoDeDonante(
                        donanteId
                );
    }

    public Categoria obtenerCategoriaActual(
            UUID donanteId
    ) {

        validarDonanteId(donanteId);

        return donanteRepository
                .obtenerPorId(donanteId)
                .map(Donante::getCategoriaActual)
                .or(misionRepository::obtenerCategoriaInicial)
                .orElseThrow(
                        () ->
                                new IllegalStateException(
                                        "No existen categorías de incentivos configuradas"
                                )
                );
    }

    public void registrarMisionCumplida(
            MisionCumplida misionCumplida
    ) {

        misionRepository.guardarMisionCumplida(
                misionCumplida
        );
    }

    public void registrarProgreso(
            ProgresoMision progreso
    ) {

        misionRepository.guardarProgreso(
                progreso
        );
    }

    public void registrarMisionCumplida(
            MisionCumplida misionCumplida,
            DestinatarioNotificacionDTO destinatario
    ) {

        misionRepository.guardarMisionCumplida(
                misionCumplida
        );

        EventoNotificacionDTO evento =
                new EventoNotificacionDTO(
                        "mision.cumplida",
                        destinatario
                );

        evento.agregarDato(
                "mision",
                misionCumplida
                        .getMision()
                        .getTitulo()
        );

        publicadorEventos.publicarEventoDeIncentivos(
                "mision.cumplida",
                evento
        );
    }

    @Transactional
    public List<MisionCumplida> evaluarMisiones(
            DonacionEvaluable donacion,
            DestinatarioNotificacionDTO destinatario,
            String handleBluesky
    ) {

        validarEvaluacion(donacion, destinatario);

        Donante donante =
                obtenerDonante(
                        donacion.donanteId()
                );

        ProgresoMision progreso =
                obtenerOCrearProgresoActivo(
                        donante
                );

        progreso
                .getMision()
                .evaluarConDonacion(
                        donacion,
                        progreso
                );

        if (!progreso.estaCompletada()) {

            misionRepository.guardarProgreso(
                    progreso
            );

            return List.of();
        }

        Mision misionCompletada =
                progreso.getMision();

        MisionCumplida cumplida =
                new MisionCumplida(
                        misionCompletada,
                        donante
                );

        registrarMisionCumplida(
                cumplida,
                destinatario
        );

        insigniasService.otorgarInsignia(
                donante.getId(),
                destinatario.getNombre(),
                handleBluesky,
                misionCompletada.getInsignia(),
                INSIGNIA_VISIBLE_AL_OBTENERSE
        );

        donante.completarMisionActiva();

        donanteRepository.guardar(
                donante
        );

        desbloquearSiguienteMisionOAscender(
                donante,
                progreso,
                misionCompletada,
                destinatario
        );

        return List.of(
                cumplida
        );
    }

    private ProgresoMision obtenerOCrearProgresoActivo(
            Donante donante
    ) {

        Optional<ProgresoMision> progresoExistente =
                misionRepository
                        .obtenerProgresoDeDonante(
                                donante.getId()
                        );

        if (progresoExistente.isPresent()) {

            ProgresoMision progreso =
                    progresoExistente.get();

            if (donante.getMisionActiva() == null) {

                donante.asignarMisionActiva(
                        progreso.getMision()
                );

                donanteRepository.guardar(
                        donante
                );
            }

            return progreso;
        }

        Categoria categoriaActual =
                obtenerOCrearCategoriaActual(
                        donante
                );

        Mision misionActiva =
                donante.getMisionActiva();

        if (misionActiva == null) {

            misionActiva =
                    misionRepository
                            .obtenerPrimeraMision(
                                    categoriaActual
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalStateException(
                                                    "La categoría "
                                                            + categoriaActual.getNombre()
                                                            + " no tiene misiones configuradas"
                                            )
                            );

            donante.asignarMisionActiva(
                    misionActiva
            );

            donanteRepository.guardar(
                    donante
            );
        }

        ProgresoMision nuevoProgreso =
                new ProgresoMision(
                        misionActiva,
                        donante
                );

        misionRepository.guardarProgreso(
                nuevoProgreso
        );

        return nuevoProgreso;
    }

    private Categoria obtenerOCrearCategoriaActual(
            Donante donante
    ) {

        if (donante.getCategoriaActual() != null) {
            return donante.getCategoriaActual();
        }

        Categoria categoriaInicial =
                misionRepository
                        .obtenerCategoriaInicial()
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "No existen categorías de incentivos configuradas"
                                        )
                        );

        donante.asignarCategoriaActual(
                categoriaInicial
        );

        donanteRepository.guardar(
                donante
        );

        return categoriaInicial;
    }

    private void desbloquearSiguienteMisionOAscender(
            Donante donante,
            ProgresoMision progreso,
            Mision misionCompletada,
            DestinatarioNotificacionDTO destinatario
    ) {

        Optional<Mision> siguienteMision =
                misionRepository
                        .obtenerMisionSiguiente(
                                misionCompletada
                        );

        if (siguienteMision.isPresent()) {

            activarMision(
                    donante,
                    progreso,
                    siguienteMision.get()
            );

            return;
        }

        ascenderCategoria(
                donante,
                progreso,
                misionCompletada.getCategoria(),
                destinatario
        );
    }

    private void activarMision(
            Donante donante,
            ProgresoMision progreso,
            Mision nuevaMision
    ) {

        donante.asignarMisionActiva(
                nuevaMision
        );

        donanteRepository.guardar(
                donante
        );

        progreso.reiniciarPara(
                nuevaMision
        );

        misionRepository.guardarProgreso(
                progreso
        );
    }

    private void ascenderCategoria(
            Donante donante,
            ProgresoMision progreso,
            Categoria categoriaActual,
            DestinatarioNotificacionDTO destinatario
    ) {

        Optional<Categoria> siguienteCategoria =
                misionRepository
                        .obtenerCategoriaSiguiente(
                                categoriaActual
                        );

        if (siguienteCategoria.isEmpty()) {

            donante.completarMisionActiva();

            donanteRepository.guardar(
                    donante
            );

            misionRepository.removerProgreso(
                    progreso
            );

            return;
        }

        Categoria nuevaCategoria =
                siguienteCategoria.get();

        donante.asignarCategoriaActual(
                nuevaCategoria
        );

        publicarCambioCategoria(
                destinatario,
                nuevaCategoria
        );

        Mision primeraMisionNuevaCategoria =
                misionRepository
                        .obtenerPrimeraMision(
                                nuevaCategoria
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "La categoría "
                                                        + nuevaCategoria.getNombre()
                                                        + " no tiene misiones configuradas"
                                        )
                        );

        activarMision(
                donante,
                progreso,
                primeraMisionNuevaCategoria
        );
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

    public Optional<MetricasDonante> obtenerMetricas(
            UUID donanteId
    ) {

        validarDonanteId(
                donanteId
        );

        return misionRepository
                .obtenerMetricasDeDonante(
                        donanteId
                );
    }

    private Donante obtenerDonante(
            UUID donanteId
    ) {

        return donanteRepository
                .obtenerPorId(
                        donanteId
                )
                .orElseThrow(
                        () ->
                                new IllegalStateException(
                                        "No existe el donante "
                                                + donanteId
                                                + " en el Servicio de Incentivos"
                                )
                );
    }

    private void validarEvaluacion(
            DonacionEvaluable donacion,
            DestinatarioNotificacionDTO destinatario
    ) {

        if (donacion == null) {
            throw new IllegalArgumentException(
                    "La donación a evaluar no puede ser null"
            );
        }

        validarDonanteId(
                donacion.donanteId()
        );

        if (destinatario == null) {
            throw new IllegalArgumentException(
                    "El evento debe contener un destinatario"
            );
        }
    }

    private void validarDonanteId(
            UUID donanteId
    ) {

        if (donanteId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El id del donante no puede estar vacío"
            );
        }
    }
}