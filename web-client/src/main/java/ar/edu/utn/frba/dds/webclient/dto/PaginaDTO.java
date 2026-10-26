package ar.edu.utn.frba.dds.webclient.dto;

import java.util.List;
import lombok.Data;

@Data
public class PaginaDTO<T> {
  private List<T> contenido;
  private int pagina;
  private int tamanio;
  private long totalElementos;
  private int totalPaginas;
}
