package ar.edu.utn.frba.dds.webclient.config;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.unit.DataSize;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice
public class ArchivoDemasiadoGrandeHandler {

  private final DataSize maximoPorArchivo;

  public ArchivoDemasiadoGrandeHandler(
      @Value("${spring.servlet.multipart.max-file-size}") DataSize maximoPorArchivo) {
    this.maximoPorArchivo = maximoPorArchivo;
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public String archivoDemasiadoGrande(HttpServletRequest request) {
    FlashMap aviso = RequestContextUtils.getOutputFlashMap(request);
    aviso.put("mensaje", "El archivo es demasiado grande");
    aviso.put("detalleMensaje",
        "Cada archivo puede pesar hasta " + maximoPorArchivo.toMegabytes() + " MB.");
    aviso.put("tipoMensaje", "error");
    return "redirect:" + paginaDeOrigen(request);
  }

  // Solo el path del Referer, para no redirigir a otro sitio
  private static String paginaDeOrigen(HttpServletRequest request) {
    String referer = request.getHeader("Referer");
    if (referer == null) {
      return "/";
    }
    try {
      String path = URI.create(referer).getPath();
      return path == null || path.isBlank() ? "/" : path;
    } catch (IllegalArgumentException e) {
      return "/";
    }
  }
}
