package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoImportacion;
import ar.edu.utn.frba.dds.donaciones.domain.importacion.ImportacionDonantes;
import ar.edu.utn.frba.dds.donaciones.dto.EstadoImportacionDTO;
import ar.edu.utn.frba.dds.donaciones.dto.ResultadoImportacionDonantes;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.ImportacionDonantesRepository;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ImportacionDonantesService {

  private final DonanteUpsertService donanteUpsertService;
  private final DonanteRepository donanteRepository;
  private final ImportacionDonantesRepository importacionRepository;
  private final ProcesadorImportacionDonantes procesador;

  public ImportacionDonantesService(DonanteUpsertService donanteUpsertService,
                                    DonanteRepository donanteRepository,
                                    ImportacionDonantesRepository importacionRepository,
                                    ProcesadorImportacionDonantes procesador) {
    this.donanteUpsertService = donanteUpsertService;
    this.donanteRepository = donanteRepository;
    this.importacionRepository = importacionRepository;
    this.procesador = procesador;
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

  // Sin @Transactional: el registro tiene que estar commiteado antes de que el hilo async lo busque
  public EstadoImportacionDTO importar(MultipartFile archivo, String autorizacion) {
    if (archivo == null || archivo.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo CSV no puede estar vacío");
    }
    if (importacionRepository.existsByEstado(EstadoImportacion.EN_CURSO)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          "Ya hay una importación en curso. Esperá a que termine para subir otro archivo.");
    }

    byte[] contenido;
    try {
      contenido = archivo.getBytes();
    } catch (IOException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo CSV", e);
    }

    ImportacionDonantes importacion = new ImportacionDonantes();
    importacion.setEstado(EstadoImportacion.EN_CURSO);
    importacion.setNombreArchivo(archivo.getOriginalFilename());
    importacion.setInicio(LocalDateTime.now());
    importacion = importacionRepository.save(importacion);

    procesador.procesar(importacion.getId(), contenido, autorizacion);

    return EstadoImportacionDTO.de(importacion);
  }

  public Optional<EstadoImportacionDTO> importacionActual() {
    return importacionRepository.findFirstByOrderByInicioDesc().map(EstadoImportacionDTO::de);
  }

  // Si el servicio se reinició a mitad de una importación, el hilo que la procesaba ya no existe:
  // sin esto quedaría EN_CURSO para siempre y bloquearía las siguientes con 409
  @EventListener(ApplicationReadyEvent.class)
  public void cerrarImportacionesInterrumpidas() {
    for (ImportacionDonantes importacion : importacionRepository.findByEstado(EstadoImportacion.EN_CURSO)) {
      importacion.setEstado(EstadoImportacion.FALLIDA);
      importacion.getErrores().add("La importación se interrumpió porque el servicio se reinició.");
      importacion.setFin(LocalDateTime.now());
      importacionRepository.save(importacion);
    }
  }
}
