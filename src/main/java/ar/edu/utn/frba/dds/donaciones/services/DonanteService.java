package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DonanteService {

  private final DonanteRepository donanteRepository;

  public DonanteService(DonanteRepository donanteRepository) {
    this.donanteRepository = donanteRepository;
  }

  public List<Donante> obtenerDonantes() {
    return donanteRepository.obtenerDonantes();
  }

  public Donante obtenerDonante(Long id) {
    validarId(id);
    return donanteRepository.buscarDonantePorId(id);
  }

    public void eliminarDonante(Long id) {
      validarId(id);
      donanteRepository.eliminarDonante(id);
    }

    private void validarId(Long id) {
      if (id == null || id <= 0) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
      }
    }

    // TODO
   // FALTA CREAR Y MODIFICAR

}
