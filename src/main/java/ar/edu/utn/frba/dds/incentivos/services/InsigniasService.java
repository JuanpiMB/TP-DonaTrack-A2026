package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.dds.incentivos.models.entities.InsigniaObtenida;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class InsigniasService {

  private final N8nDifusionService difusionService;
  @Getter
  private final List<InsigniaObtenida> historial = new ArrayList<>();

  public InsigniaObtenida otorgarInsignia(String donanteId, String donanteNombre,
      String handleBluesky, Insignia insignia) {

    InsigniaObtenida insigniaObtenida = new InsigniaObtenida(
        donanteId, donanteNombre, handleBluesky, insignia);

    historial.add(insigniaObtenida);
    difusionService.difundirInsignia(insigniaObtenida);

    return insigniaObtenida;
  }

}
