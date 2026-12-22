package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.bienes.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.exceptions.SolicitudInvalidaException;
import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ValidadorSolicitudes {

  public void validarDonacion(DonacionRequest request) {
    Map<String, String> errores = new LinkedHashMap<>();
    if (request == null) {
      throw new SolicitudInvalidaException(Map.of("solicitud", "Los datos son obligatorios"));
    }
    if (request.donanteId() == null) {
      errores.put("donanteId", "El donante es obligatorio");
    }
    if (request.items() == null || request.items().isEmpty()) {
      errores.put("items", "La donación debe tener al menos un bien");
    } else {
      LocalDate hoy = LocalDate.now();
      for (int i = 0; i < request.items().size(); i++) {
        String campo = "items[" + i + "]";
        BienADonar item = request.items().get(i);
        if (item == null) {
          errores.put(campo, "El bien a donar es obligatorio");
          continue;
        }
        validarCantidad(item.getCantidad(), campo + ".cantidad", errores);
        validarBien(item.getBien(), campo + ".bien", errores);
        if (item.getBien() != null && Boolean.TRUE.equals(item.getBien().getEsPerecedero())
            && item.getFechaDeVencimiento() == null) {
          errores.put(campo + ".fechaDeVencimiento",
              "Los bienes perecederos deben tener fecha de vencimiento");
        } else if (item.getFechaDeVencimiento() != null
            && item.getFechaDeVencimiento().isBefore(hoy)) {
          errores.put(campo + ".fechaDeVencimiento", "La fecha de vencimiento ya pasó");
        }
      }
    }
    rechazarSiHayErrores(errores);
  }

  public void validarNecesidad(NecesidadRequest request) {
    Map<String, String> errores = new LinkedHashMap<>();
    if (request == null) {
      throw new SolicitudInvalidaException(Map.of("solicitud", "Los datos son obligatorios"));
    }
    validarTexto(request.descripcion(), "descripcion", errores);
    validarSubcategoria(request.subcategoria(), "subcategoria", errores);
    if (!request.esExtraordinaria() && request.periodo() == null) {
      errores.put("periodo", "Las necesidades recurrentes deben tener un período");
    }
    if (request.esExtraordinaria() && (request.motivo() == null || request.motivo().isBlank())) {
      errores.put("motivo", "Las necesidades extraordinarias deben indicar un motivo");
    }
    if (request.bienesPedidos() == null || request.bienesPedidos().isEmpty()) {
      errores.put("bienesPedidos", "La necesidad debe tener al menos un bien solicitado");
    } else {
      for (int i = 0; i < request.bienesPedidos().size(); i++) {
        String campo = "bienesPedidos[" + i + "]";
        BienPedido pedido = request.bienesPedidos().get(i);
        if (pedido == null) {
          errores.put(campo, "El bien solicitado es obligatorio");
          continue;
        }
        validarCantidad(pedido.getCantidadSolicitada(), campo + ".cantidadSolicitada", errores);
        validarBien(pedido.getBienSolicitado(), campo + ".bienSolicitado", errores);
        if (pedido.getCantidadCubierta() == null || pedido.getCantidadCubierta() < 0) {
          errores.put(campo + ".cantidadCubierta", "La cobertura no puede ser nula ni negativa");
        }
      }
    }
    rechazarSiHayErrores(errores);
  }

  private void validarBien(Bien bien, String campo, Map<String, String> errores) {
    if (bien == null) {
      errores.put(campo, "Los datos del bien son obligatorios");
      return;
    }
    validarTexto(bien.getDescripcion(), campo + ".descripcion", errores);
    validarTexto(bien.getUnidad(), campo + ".unidad", errores);
    validarSubcategoria(bien.getSubcategoria(), campo + ".subcategoria", errores);
    if (bien.getEsPerecedero() == null) {
      errores.put(campo + ".esPerecedero", "Indicá si el bien es perecedero");
    }
    validarMedida(bien.getPesoKg(), campo + ".pesoKg", errores);
    validarMedida(bien.getVolumenM3(), campo + ".volumenM3", errores);
  }

  private void validarSubcategoria(Subcategoria subcategoria, String campo,
                                   Map<String, String> errores) {
    if (subcategoria == null || (subcategoria.getId_subcategoria() == null
        && (subcategoria.getNombre() == null || subcategoria.getNombre().isBlank()))) {
      errores.put(campo, "La subcategoría debe indicar un identificador o nombre válido");
    }
  }

  private void validarTexto(String valor, String campo, Map<String, String> errores) {
    if (valor == null || valor.isBlank()) {
      errores.put(campo, "Este campo es obligatorio y no puede estar vacío");
    }
  }

  private void validarCantidad(Integer valor, String campo, Map<String, String> errores) {
    if (valor == null || valor <= 0) {
      errores.put(campo, "La cantidad debe ser mayor a cero");
    }
  }

  private void validarMedida(Double valor, String campo, Map<String, String> errores) {
    if (valor != null && (!Double.isFinite(valor) || valor < 0)) {
      errores.put(campo, "La medida debe ser un número finito mayor o igual a cero");
    }
  }

  private void rechazarSiHayErrores(Map<String, String> errores) {
    if (!errores.isEmpty()) {
      throw new SolicitudInvalidaException(errores);
    }
  }
}
