package com.example.demo.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "dni", unique = true, length = 8)
    private String dni;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "telefono", length = 15)
    private String telefono;

    @Column(name = "correo", nullable = false, unique = true, length = 100)
    private String correo;

    @Column(name = "contrasena", nullable = false, length = 100)
    private String contrasena;

    @Column(name = "rol", nullable = false, length = 30)
    private String rol;

    @Column(name = "estado", length = 20)
    private String estado = "ACTIVO";

    @Column(name = "reset_token", length = 100)
    private String resetToken;

    @Column(name = "token_expira")
    private java.time.LocalDateTime tokenExpira;

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }

    public java.time.LocalDateTime getTokenExpira() { return tokenExpira; }
    public void setTokenExpira(java.time.LocalDateTime tokenExpira) { this.tokenExpira = tokenExpira; }

    @ManyToOne
    @JoinColumn(name = "id_seccion")
    private Seccion seccion;

    public Usuario() {}

    public Usuario(String codigo, String dni, String nombre, String telefono, String correo,
                   String contrasena, String rol, String estado, Seccion seccion) {
        this.codigo = codigo;
        this.dni = dni;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estado = estado;
        this.seccion = seccion;
    }

    // Getters y Setters
    public Integer getIdUsuario() { 
        return idUsuario; 
    }
    public void setIdUsuario(Integer idUsuario) { 
        this.idUsuario = idUsuario; 
    }

    public String getCodigo() { 
        return codigo; 
    }
    public void setCodigo(String codigo) { 
        this.codigo = codigo; 
    }

    public String getDni() { 
        return dni; 
    }
    public void setDni(String dni) { 
        this.dni = dni; 
    }

    public String getNombre() {
         return nombre; 
        }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getTelefono() { 
        return telefono; 
    }
    public void setTelefono(String telefono) {
         this.telefono = telefono; 
        }

    public String getCorreo() { 
        return correo; 
    }
    public void setCorreo(String correo) { 
        this.correo = correo; 
    }

    public String getContrasena() { 
        return contrasena; 
    }
    public void setContrasena(String contrasena) { 
        this.contrasena = contrasena;
     }

    public String getRol() {
         return rol; 
        }
    public void setRol(String rol) { 
        this.rol = rol;
     }

    public String getEstado() { 
        return estado; 
    }
    public void setEstado(String estado) { 
        this.estado = estado; 
    }

    public Seccion getSeccion() { 
        return seccion; 
    }
    public void setSeccion(Seccion seccion) { 
        this.seccion = seccion; 
    }
}