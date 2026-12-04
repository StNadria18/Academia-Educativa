package com.example.demo.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "seccion")
public class Seccion implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seccion")
    private Integer idSeccion;

    @Column(name = "nombre_seccion", nullable = false, unique = true)
    private String nombreSeccion;

    @OneToMany(mappedBy = "seccion")
    private List<Usuario> usuarios;

    public Seccion() {}

    public Seccion(Integer idSeccion, String nombreSeccion) {
        this.idSeccion = idSeccion;
        this.nombreSeccion = nombreSeccion;
    }

    public Integer getIdSeccion() { 
        return idSeccion; 
    }
    public void setIdSeccion(Integer idSeccion) { 
        this.idSeccion = idSeccion; 
    }

    public String getNombreSeccion() { 
        return nombreSeccion; 
    }
    public void setNombreSeccion(String nombreSeccion) { 
        this.nombreSeccion = nombreSeccion; 
    }

    public List<Usuario> getUsuarios() { 
        return usuarios; 
    }
    public void setUsuarios(List<Usuario> usuarios) { 
        this.usuarios = usuarios; 
    }
}