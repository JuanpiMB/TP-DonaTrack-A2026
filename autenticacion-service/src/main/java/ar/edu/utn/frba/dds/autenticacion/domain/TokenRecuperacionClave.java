package ar.edu.utn.frba.dds.autenticacion.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "tokens_recuperacion_clave")
@Getter
@NoArgsConstructor
public class TokenRecuperacionClave {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @JdbcTypeCode(SqlTypes.CHAR)
  @Column(length = 36)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_usuario", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private Usuario usuario;

  @Column(nullable = false, unique = true, length = 64)
  private String hash;

  @Column(nullable = false)
  private LocalDateTime creadoEn;

  @Column(nullable = false)
  private LocalDateTime venceEn;

  private LocalDateTime usadoEn;

  public TokenRecuperacionClave(Usuario usuario, String hash, LocalDateTime creadoEn,
                                LocalDateTime venceEn) {
    this.usuario = usuario;
    this.hash = hash;
    this.creadoEn = creadoEn;
    this.venceEn = venceEn;
  }

  public boolean vigente(LocalDateTime ahora) {
    return usadoEn == null && ahora.isBefore(venceEn);
  }

  public void usar(LocalDateTime ahora) {
    this.usadoEn = ahora;
  }
}
