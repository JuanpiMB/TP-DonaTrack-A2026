package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.logistica.services.ports.fotos.AlmacenFotos;
import ar.edu.utn.frba.dds.logistica.services.ports.fotos.FotoAlmacenada;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;
import com.mongodb.client.model.Filters;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Optional;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

@Component
public class GridFsAlmacenFotos implements AlmacenFotos {

  private static final String CLAVE_TIPO = "tipoContenido";
  private static final String TIPO_DESCONOCIDO = "application/octet-stream";

  private final GridFSBucket bucket;

  public GridFsAlmacenFotos(GridFSBucket bucket) {
    this.bucket = bucket;
  }

  @Override
  public String guardar(byte[] contenido, String nombreArchivo, String tipoContenido) {
    GridFSUploadOptions opciones = new GridFSUploadOptions()
        .metadata(new Document(CLAVE_TIPO, tipoContenido));
    ObjectId id = bucket.uploadFromStream(
        nombreArchivo, new ByteArrayInputStream(contenido), opciones);
    return id.toHexString();
  }

  @Override
  public Optional<FotoAlmacenada> buscar(String idFoto) {
    if (idFoto == null || !ObjectId.isValid(idFoto)) {
      return Optional.empty();
    }
    ObjectId id = new ObjectId(idFoto);
    GridFSFile archivo = bucket.find(Filters.eq("_id", id)).first();
    if (archivo == null) {
      return Optional.empty();
    }

    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    bucket.downloadToStream(id, bytes);
    return Optional.of(new FotoAlmacenada(bytes.toByteArray(), tipoDe(archivo)));
  }

  private static String tipoDe(GridFSFile archivo) {
    Document metadata = archivo.getMetadata();
    String tipo = metadata != null ? metadata.getString(CLAVE_TIPO) : null;
    return tipo != null ? tipo : TIPO_DESCONOCIDO;
  }
}
