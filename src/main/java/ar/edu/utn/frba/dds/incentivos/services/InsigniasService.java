package ar.edu.utn.frba.dds.incentivos.services;

import ar.edu.utn.frba.dds.incentivos.models.entities.Insignia;
import ar.edu.utn.frba.dds.incentivos.models.entities.InsigniaObtenida;
import java.util.ArrayList;
import java.util.List;

import java.util.stream.Collectors;
import lombok.Data;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InsigniasService {
  
  private final N8nDifusionService difusionService;
  private final List<InsigniaObtenida> historial = new ArrayList<>();

  public InsigniaObtenida otorgarInsignia(String donanteId, String donanteNombre, String handleBluesky, Insignia insignia, boolean esVisible) {

    InsigniaObtenida insigniaObtenida = new InsigniaObtenida(donanteId, donanteNombre, handleBluesky, insignia, esVisible);
    historial.add(insigniaObtenida);
    difusionService.difundirInsignia(insigniaObtenida);
    return insigniaObtenida;

  }

  public List<InsigniaObtenida> getInsigniasByDonanteId(String donanteId) {
    return historial.stream()
        .filter(io -> io.getDonanteId().equals(donanteId))
        .collect(Collectors.toList());
  }


}
