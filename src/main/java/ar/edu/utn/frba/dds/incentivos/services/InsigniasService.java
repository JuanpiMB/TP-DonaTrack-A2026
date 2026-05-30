package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.dds.incentivos.models.entities.InsigniaObtenida;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import lombok.Data;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Data
public class InsigniasService {
  @NonNull private N8nDifusionService difusionService;
  @NonNull private List<InsigniaObtenida> historial = new ArrayList<>();

  public InsigniaObtenida otorgarInsignia(String donanteId, String donanteNombre,
      String handleBluesky, Insignia insignia) {

    InsigniaObtenida insigniaObtenida = new InsigniaObtenida(donanteId, donanteNombre, handleBluesky, insignia, LocalDateTime.now());

    historial.add(insigniaObtenida);
    difusionService.difundirInsignia(insigniaObtenida);

    return insigniaObtenida;
  }

}
