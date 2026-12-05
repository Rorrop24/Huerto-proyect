package cl.duoc.huerto.usuarios.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 80, unique = true)
    private String correo;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(name = "hash_contrasena", nullable = false, length = 100)
    private String hashContrasena;

    @Column(nullable = false, length = 40)
    private String sal;

    @Column(name = "codigo_recuperacion", length = 6)
    private String codigoRecuperacion;

    @Column(name = "vencimiento_recuperacion")
    private LocalDateTime vencimientoRecuperacion;

    public Usuario() { }

    public Usuario(String nombre, String correo, Rol rol) {
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    // "USR-001": el código que usa el microservicio del huerto como responsable o autor.
    public String getCodigo() { return id == null ? null : String.format("USR-%03d", id); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }
    public String getSal() { return sal; }
    public void setSal(String sal) { this.sal = sal; }
    public String getCodigoRecuperacion() { return codigoRecuperacion; }
    public void setCodigoRecuperacion(String codigoRecuperacion) { this.codigoRecuperacion = codigoRecuperacion; }
    public LocalDateTime getVencimientoRecuperacion() { return vencimientoRecuperacion; }
    public void setVencimientoRecuperacion(LocalDateTime vencimientoRecuperacion) { this.vencimientoRecuperacion = vencimientoRecuperacion; }
}
