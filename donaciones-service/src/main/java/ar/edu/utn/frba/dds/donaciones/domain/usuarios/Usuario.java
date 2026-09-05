package ar.edu.utn.frba.dds.donaciones.domain.usuarios;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name="usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_usuario;

    @Column(name = "nombre_usuario")
    private String nombreDeUsuario;

    @Column(name = "contraseña")
    private String contraseña;
}
