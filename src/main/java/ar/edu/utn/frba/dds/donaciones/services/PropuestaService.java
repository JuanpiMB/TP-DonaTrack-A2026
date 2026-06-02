package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PropuestaService {
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final PropuestaRepository propuestaRepository;
    private final NotificacionService notificacionService;
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;

    public PropuestaService(PropuestaRepository propuestaRepository,
                            EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                            NotificacionService notificacionService,
                            DonacionRepository donacionRepository,
                            DonanteRepository donanteRepository){
        this.propuestaRepository = propuestaRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.notificacionService = notificacionService;
        this.donacionRepository = donacionRepository;
        this.donanteRepository = donanteRepository;
    }

    public List<PropuestaAsignacion> obtenerPropuestas(){
        return propuestaRepository.obtenerPropuestas();
    }

    public void añadirPropuestas(List<PropuestaAsignacion> propuestas){
        propuestaRepository.añadirPropuestas(propuestas);
    }

    public void asignarEntidad(Long idPropuesta, Long idEntidad){
        PropuestaAsignacion propuestaAsignacion = propuestaRepository.obtenerPropuestaPorId(idPropuesta);
        EntidadBeneficiaria entidad = entidadBeneficiariaRepository.buscarEntidadPorId(idEntidad);
        propuestaAsignacion.propuestaResuelta(entidad);
        Donacion donacion = donacionRepository.buscarDonacionPorId(propuestaAsignacion.getDonacion().getIdDonacion());
        Donante donante = donanteRepository.buscarDonantePorId(donacion.getIdDonanteAsociado());
        notificarEntidad(entidad, propuestaAsignacion);
        notificarDonante(donante, propuestaAsignacion);
    }

    private void notificarEntidad(EntidadBeneficiaria entidad, PropuestaAsignacion propuesta){
        Representante representante = entidad.getRepresentantes().get(0);
        Contacto contacto = representante.getMedioContacto().getContactoPredeterminado();
        Destinatario destinatario = new Destinatario(representante.getNombre(), contacto);
        notificacionService.procesarYEnviar(destinatario, contacto.getTipo(),"donacion.asignada.entidad" , Map.of("nombre", entidad.getRazonSocial())); // donacion.asignada.entidad
    }

    private void notificarDonante(Donante donante, PropuestaAsignacion propuesta){
        Contacto contacto = donante.getPerfilDeContacto().getContactoPredeterminado();
        Destinatario destinatario = new Destinatario(donante.getNombre(), contacto);
        notificacionService.procesarYEnviar(destinatario, contacto.getTipo(),"donacion.asignada.donante", Map.of("nombre", donante.getNombre())); // donacion.asignada.entidad
    }

}
