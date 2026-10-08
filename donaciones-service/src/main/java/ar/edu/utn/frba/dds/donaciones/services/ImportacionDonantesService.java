package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDocumento;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.dto.FilaDonanteCsv;
import ar.edu.utn.frba.dds.donaciones.dto.ResultadoImportacionDonantes;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ImportacionDonantesService {

  private static final int COLUMNAS_ESPERADAS = 6;

  private final DonanteUpsertService donanteUpsertService;
  private final DonanteRepository donanteRepository;

  public ImportacionDonantesService(DonanteUpsertService donanteUpsertService,
                                    DonanteRepository donanteRepository) {
    this.donanteUpsertService = donanteUpsertService;
    this.donanteRepository = donanteRepository;
  }

  public int cuentasPendientes() {
    return donanteRepository.findByUsuarioIsNotNull().size();
  }

  // Cada donante en su propia transacción: si uno falla, los demás igual quedan con cuenta
  public ResultadoImportacionDonantes crearCuentasPendientes() {
    int creadas = 0;
    List<String> errores = new ArrayList<>();

    for (Donante donante : donanteRepository.findByUsuarioIsNotNull()) {
      try {
        donanteUpsertService.migrarCuentaVieja(donante.getId());
        creadas++;
      } catch (ResponseStatusException e) {
        errores.add(CuentaDonanteService.correoDe(donante) + ": " + e.getReason());
      } catch (RuntimeException e) {
        errores.add(CuentaDonanteService.correoDe(donante) + ": " + e.getMessage());
      }
    }

    return new ResultadoImportacionDonantes(creadas, 0, errores);
  }

  public ResultadoImportacionDonantes importar(MultipartFile archivo) {
    if (archivo == null || archivo.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo CSV no puede estar vacío");
    }

    int creados = 0;
    int actualizados = 0;
    List<String> errores = new ArrayList<>();

    try (
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8));
        CSVParser parser = CSVFormat.DEFAULT.parse(reader)
    ) {
      boolean esEncabezado = true;
      int numeroLinea = 0;

      for (CSVRecord record : parser) {
        numeroLinea++;

        if (esEncabezado) {
          esEncabezado = false;
          continue;
        }

        try {
          FilaDonanteCsv fila = parsearFila(record);
          boolean esNuevo = donanteUpsertService.upsertDesdeFilaCsv(fila);

          if (esNuevo) {
            creados++;
          } else {
            actualizados++;
          }
        } catch (ResponseStatusException e) {
          errores.add("Línea " + numeroLinea + ": " + e.getReason());
        } catch (RuntimeException e) {
          errores.add("Línea " + numeroLinea + ": " + e.getMessage());
        }
      }
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo CSV", e);
    }

    return new ResultadoImportacionDonantes(creados, actualizados, errores);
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
    String email = record.get(4).trim();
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
