package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.logistica.services.ports.fotos.AlmacenFotos;
import ar.edu.utn.frba.dds.logistica.services.ports.fotos.FotoNoGuardadaException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CloudinaryAlmacenFotos implements AlmacenFotos {

  private final Cloudinary cloudinary;
  private final String carpeta;

  public CloudinaryAlmacenFotos(Cloudinary cloudinary,
                                @Value("${cloudinary.carpeta}") String carpeta) {
    this.cloudinary = cloudinary;
    this.carpeta = carpeta;
  }

  @Override
  public String guardar(byte[] contenido) {
    try {
      Map<?, ?> resultado = cloudinary.uploader().upload(contenido,
          ObjectUtils.asMap("folder", carpeta, "resource_type", "image"));
      return (String) resultado.get("secure_url");
    } catch (Exception e) {
      throw new FotoNoGuardadaException(e);
    }
  }
}
