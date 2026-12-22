package ar.edu.utn.frba.dds.autenticacion.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Locale;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "usuarios",
    uniqueConstraints = @UniqueConstraint(columnNames = {"proveedor", "id_externo"}))
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @JdbcTypeCode(SqlTypes.CHAR)
  @Column(length = 36)
  private UUID id;

  @Column(nullable = false, unique = true)
  private String correo;

  private String clave;

  @Column(nullable = false)
  private String nombre;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Rol rol;

  @Enumerated(EnumType.STRING)
  private TipoDonante tipoDonante;

  @JdbcTypeCode(SqlTypes.CHAR)
  @Column(length = 36)
  private UUID idDominio;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @ColumnDefault("'LOCAL'")
  private Proveedor proveedor = Proveedor.LOCAL;

  private String idExterno;

  @Column(nullable = false)
  @ColumnDefault("false")
  private boolean debeCambiarClave;

  public static String normalizarCorreo(String correo) {
    return correo.trim().toLowerCase(Locale.ROOT);
  }
}
