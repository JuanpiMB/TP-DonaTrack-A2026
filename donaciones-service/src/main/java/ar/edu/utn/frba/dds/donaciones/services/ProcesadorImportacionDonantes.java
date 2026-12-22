package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.config.AsyncConfig;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoImportacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDocumento;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.domain.importacion.ImportacionDonantes;
import ar.edu.utn.frba.dds.donaciones.dto.FilaDonanteCsv;
import ar.edu.utn.frba.dds.donaciones.repositories.ImportacionDonantesRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProcesadorImportacionDonantes {

  private static final Logger log = LoggerFactory.getLogger(ProcesadorImportacionDonantes.class);
  private static final int COLUMNAS_ESPERADAS = 6;
  private static final int LARGO_MAXIMO_ERROR = 255;

  private final ImportacionDonantesRepository importacionRepository;
  private final DonanteUpsertService donanteUpsertService;
  private final int cadaFilas;

  public ProcesadorImportacionDonantes(ImportacionDonantesRepository importacionRepository,
                                       DonanteUpsertService donanteUpsertService,
                                       @Value("${importacion.progreso.cada-filas}") int cadaFilas) {
    this.importacionRepository = importacionRepository;
    this.donanteUpsertService = donanteUpsertService;
    this.cadaFilas = cadaFilas;
  }

  @Async(AsyncConfig.IMPORTACION_EXECUTOR)
  public void procesar(UUID idImportacion, byte[] contenido, String autorizacion) {
    ImportacionDonantes importacion = importacionRepository.findById(idImportacion).orElse(null);
    if (importacion == null) {
      log.warn("No existe la importación {}", idImportacion);
      return;
    }

    try {
      importacion.setTotalFilas(contarFilas(contenido));
      importacion = importacionRepository.save(importacion);

      try (CSVParser parser = CSVFormat.DEFAULT.parse(lector(contenido))) {
        boolean esEncabezado = true;
        int numeroLinea = 0;

        for (CSVRecord record : parser) {
          numeroLinea++;
          if (esEncabezado) {
            esEncabezado = false;
            continue;
          }

          procesarFila(importacion, record, numeroLinea, autorizacion);
          importacion.setTotalProcesados(importacion.getTotalProcesados() + 1);

          if (importacion.getTotalProcesados() % cadaFilas == 0) {
            importacion = importacionRepository.save(importacion);
          }
        }
      }

      importacion.setEstado(EstadoImportacion.FINALIZADA);
    } catch (Exception e) {
      log.error("Falló la importación {}. tipo={}", idImportacion, e.getClass().getSimpleName());
      importacion.setEstado(EstadoImportacion.FALLIDA);
      agregarError(importacion, "La importación se interrumpió: " + e.getMessage());
    }

    importacion.setFin(LocalDateTime.now());
    importacionRepository.save(importacion);
  }

  private void procesarFila(ImportacionDonantes importacion, CSVRecord record, int numeroLinea,
                            String autorizacion) {
    try {
      boolean esNuevo = donanteUpsertService.upsertDesdeFilaCsv(parsearFila(record), autorizacion);
      if (esNuevo) {
        importacion.setTotalCreados(importacion.getTotalCreados() + 1);
      } else {
        importacion.setTotalActualizados(importacion.getTotalActualizados() + 1);
      }
    } catch (ResponseStatusException e) {
      agregarError(importacion, "Línea " + numeroLinea + ": " + e.getReason());
    } catch (RuntimeException e) {
      agregarError(importacion, "Línea " + numeroLinea + ": " + e.getMessage());
    }
  }

  private int contarFilas(byte[] contenido) throws IOException {
    try (CSVParser parser = CSVFormat.DEFAULT.parse(lector(contenido))) {
      int registros = 0;
      for (CSVRecord ignored : parser) {
        registros++;
      }
      return Math.max(0, registros - 1);
    }
  }

  private static Reader lector(byte[] contenido) {
    return new InputStreamReader(new ByteArrayInputStream(contenido), StandardCharsets.UTF_8);
  }

  // La columna de errores es VARCHAR(255): un mensaje más largo haría fallar el save
  private static void agregarError(ImportacionDonantes importacion, String error) {
    importacion.getErrores().add(error.length() > LARGO_MAXIMO_ERROR
        ? error.substring(0, LARGO_MAXIMO_ERROR)
        : error);
  }

  private FilaDonanteCsv parsearFila(CSVRecord record) {
    if (record.size() < COLUMNAS_ESPERADAS) {
      throw new IllegalArgumentException(
          "Se esperaban " + COLUMNAS_ESPERADAS + " columnas y se encontraron " + record.size());
    }

    TipoDonante tipoPersona = parsearTipoPersona(record.get(0));
    TipoDocumento tipoDocumento = parsearTipoDocumento(record.get(1));
    String numeroDocumento = record.get(2).trim();
    String nombreORazonSocial = record.get(3).trim();
    String email = record.get(4).trim().toLowerCase(Locale.ROOT);
    String telefono = record.get(5).trim();

    if (nombreORazonSocial.isBlank()) {
      throw new IllegalArgumentException("El nombre/razón social es obligatorio");
    }
    if (email.isBlank()) {
      throw new IllegalArgumentException("El email es obligatorio");
    }

    return new FilaDonanteCsv(tipoPersona, tipoDocumento, numeroDocumento, nombreORazonSocial, email, telefono);
  }

  private TipoDonante parsearTipoPersona(String valor) {
    String normalizado = normalizar(valor);
    return switch (normalizado) {
      case "HUMANA", "HUMANO" -> TipoDonante.HUMANO;
      case "JURIDICA", "JURIDICO" -> TipoDonante.JURIDICO;
      default -> throw new IllegalArgumentException("TipoPersona inválido: " + valor);
    };
  }

  private TipoDocumento parsearTipoDocumento(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }

    try {
      return TipoDocumento.valueOf(normalizar(valor));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("TipoDoc inválido: " + valor);
    }
  }

  private String normalizar(String valor) {
    return valor.trim().toUpperCase()
        .replace("Á", "A").replace("É", "E").replace("Í", "I")
        .replace("Ó", "O").replace("Ú", "U");
  }
}
