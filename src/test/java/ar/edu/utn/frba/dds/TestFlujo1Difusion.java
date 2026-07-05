package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import ar.edu.utn.frba.dds.incentivos.services.InsigniasService;
import ar.edu.utn.frba.dds.incentivos.services.N8nDifusionService;

public class TestFlujo1Difusion {

  public static void main(String[] args) {
    Insignia insignia = new Insignia(
        "insignia-001",
        "Donante Frecuente",
        "Completó 10 donaciones en DonaTrack"
    );

    N8nDifusionService difusionService = new N8nDifusionService();
    InsigniasService insigniasService = new InsigniasService(difusionService);

    InsigniaObtenida resultado = insigniasService.otorgarInsignia(
        "donante-042",
        "María Gómez",
        "mariagomez.bsky.social",
        insignia,
        true
    );

    System.out.println("Insignia otorgada: " + resultado.getInsignia().getNombre());
    System.out.println("Donante: " + resultado.getDonanteNombre());
  }
}
