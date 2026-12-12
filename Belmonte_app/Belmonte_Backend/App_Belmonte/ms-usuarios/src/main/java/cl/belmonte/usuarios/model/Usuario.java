package cl.belmonte.usuarios.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario", uniqueConstraints = @UniqueConstraint(name = "uk_usuario_correo", columnNames = "correo"))
public class Usuario {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(nullable = false, length = 120)
  private String nombre;
  @Column(nullable = false, length = 180)
  private String correo;
  @Column(name = "password_hash", nullable = false, length = 100)
  private String passwordHash;
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 25)
  private Rol rol = Rol.SOLICITANTE;

  protected Usuario() {
  }

  public Usuario(String nombre, String correo, String hash, Rol rol) {
    this.nombre = nombre;
    this.correo = correo;
    this.passwordHash = hash;
    this.rol = rol;
  }

  public Long getId() {
    return id;
  }

  public String getNombre() {
    return nombre;
  }

  public String getCorreo() {
    return correo;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public Rol getRol() {
    return rol;
  }

  public void setRol(Rol rol) {
    this.rol = rol;
  }
}
