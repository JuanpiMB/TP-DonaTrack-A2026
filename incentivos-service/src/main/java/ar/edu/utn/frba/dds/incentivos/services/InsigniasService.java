package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import ar.edu.utn.frba.dds.incentivos.repositories.InsigniaRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InsigniasService {

  private final N8nDifusionService difusionService;
  private final InsigniaRepository insigniaRepository;

  public InsigniaObtenida otorgarInsignia(
          UUID donanteId,
          String donanteNombre,
          String handleBluesky,
          Insignia insignia,
          boolean esVisible
  ) {

    InsigniaObtenida insigniaObtenida = new InsigniaObtenida(
            donanteId,
            donanteNombre,
            handleBluesky,
            insignia,
            esVisible
    );

    InsigniaObtenida guardada =
            insigniaRepository.guardar(insigniaObtenida);

    difusionService.difundirInsignia(guardada);

    return guardada;
  }

  public List<InsigniaObtenida> getInsigniasByDonanteId(UUID donanteId) {
    return insigniaRepository.obtenerPorDonanteId(donanteId);
  }
}