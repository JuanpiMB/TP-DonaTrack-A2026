package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import ar.edu.utn.frba.dds.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.incentivos.repositories.InsigniaRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InsigniasService {

  private final N8nDifusionService difusionService;
  private final InsigniaRepository insigniaRepository;
  private final DonanteRepository donanteRepository;

  public InsigniaObtenida otorgarInsignia(
          UUID donanteId,
          String donanteNombre,
          String handleBluesky,
          Insignia insignia,
          boolean esVisible
  ) {

    if (donanteId == null) {
      throw new IllegalArgumentException(
              "El id del donante no puede ser null"
      );
    }

    if (insignia == null) {
      throw new IllegalArgumentException(
              "La insignia no puede ser null"
      );
    }

    Donante donante =
            donanteRepository
                    .obtenerPorId(donanteId)
                    .orElseThrow(
                            () ->
                                    new IllegalStateException(
                                            "No existe el donante "
                                                    + donanteId
                                                    + " en el Servicio de Incentivos"
                                    )
                    );

    InsigniaObtenida insigniaObtenida =
            new InsigniaObtenida(
                    donante,
                    donanteNombre,
                    handleBluesky,
                    insignia,
                    esVisible
            );

    /*
     * Mantenemos consistente también el modelo
     * en memoria, tal como indica el DCL.
     */
    donante.otorgarInsignia(
            insigniaObtenida
    );

    /*
     * InsigniaObtenida es el lado propietario
     * de la relación porque contiene donante_id,
     * por eso es la entidad que efectivamente
     * debemos persistir.
     */
    InsigniaObtenida guardada =
            insigniaRepository.guardar(
                    insigniaObtenida
            );

    boolean publicada =
            difusionService.difundirInsignia(
                    guardada
            );

    if (publicada) {

      guardada.marcarComoPublicada();

      guardada =
              insigniaRepository.guardar(
                      guardada
              );
    }

    return guardada;
  }

  public List<InsigniaObtenida> getInsigniasByDonanteId(
          UUID donanteId
  ) {

    if (donanteId == null) {
      throw new IllegalArgumentException(
              "El id del donante no puede ser null"
      );
    }

    return insigniaRepository
            .obtenerPorDonanteId(
                    donanteId
            );
  }

  @Transactional
  public InsigniaObtenida configurarVisibilidad(
          UUID donanteId,
          String insigniaId,
          boolean esVisible
  ) {

    InsigniaObtenida insigniaObtenida =
            insigniaRepository
                    .obtenerDeDonante(
                            donanteId,
                            insigniaId
                    )
                    .orElseThrow(
                            () ->
                                    new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "El donante no tiene obtenida la insignia "
                                                    + insigniaId
                                    )
                    );

    insigniaObtenida.configurarVisibilidad(esVisible);

    return insigniaRepository.guardar(
            insigniaObtenida
    );
  }
}