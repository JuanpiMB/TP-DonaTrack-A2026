
package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PropuestaRepository
        extends JpaRepository<PropuestaAsignacion, UUID> {

  // Buscar una propuesta por su identificador.

  @Query("""
            SELECT propuesta
            FROM PropuestaAsignacion propuesta
            WHERE propuesta.id_propuesta = :idPropuesta
            """)
  PropuestaAsignacion encontrarPropuestaPorId(
          @Param("idPropuesta") UUID idPropuesta
  );

  // Buscar todas las propuestas de una donación resultante.

  @Query("""
            SELECT propuesta
            FROM PropuestaAsignacion propuesta
            WHERE propuesta.donacion.id_donacion_resultante =
                  :idDonacionResultante
            """)
  List<PropuestaAsignacion> findByIdDonacionResultante(
          @Param("idDonacionResultante")
          UUID idDonacionResultante
  );

  // NUEVO:
  // Buscar propuestas de un estado determinado
  // cuya entidad final sea la entidad indicada.

  @Query("""
            SELECT propuesta
            FROM PropuestaAsignacion propuesta
            WHERE propuesta.entidadFinal.id_entidad_beneficiaria = :idEntidad
              AND propuesta.estado = :estado
            """)
  List<PropuestaAsignacion> buscarPorEntidadYEstado(
          @Param("idEntidad") UUID idEntidad,
          @Param("estado") EstadoPropuesta estado
  );

  // Las propuestas sin resolver de las donaciones que siguen en depósito: las que se recalculan
  @Query("""
            SELECT propuesta
            FROM PropuestaAsignacion propuesta
            WHERE propuesta.estado = :estado
              AND propuesta.donacion.estado = :estadoDonacion
            """)
  List<PropuestaAsignacion> buscarPorEstadoYEstadoDonacion(
          @Param("estado") EstadoPropuesta estado,
          @Param("estadoDonacion") EstadoDonacion estadoDonacion
  );

  // Por entidad, cuántas donaciones se le asignaron desde una fecha (según el historial de estados)
  @Query("""
            SELECT propuesta.entidadFinal.id_entidad_beneficiaria, COUNT(DISTINCT propuesta)
            FROM PropuestaAsignacion propuesta
            JOIN propuesta.donacion resultante
            JOIN resultante.historialEstados cambio
            WHERE propuesta.estado = :confirmada
              AND cambio.estadoCambiado = :asignada
              AND cambio.fechaCambio >= :desde
            GROUP BY propuesta.entidadFinal.id_entidad_beneficiaria
            """)
  List<Object[]> contarAsignacionesPorEntidadDesde(
          @Param("confirmada") EstadoPropuesta confirmada,
          @Param("asignada") EstadoDonacion asignada,
          @Param("desde") Date desde
  );
}
