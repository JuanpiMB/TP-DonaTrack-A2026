package ar.edu.utn.frba.dds.webclient.dto;

import lombok.Data;

@Data
public class ApiRespuesta<T> {
  private String status;
  private T data;
}
