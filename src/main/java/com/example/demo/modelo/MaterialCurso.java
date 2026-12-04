package com.example.demo.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "materiales_curso")
public class MaterialCurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_material")
    private Integer idMaterial;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    @Column(name = "ruta_archivo", nullable = false)
    private String rutaArchivo;

    @Column(name = "fecha_subida", nullable = false)
    private String fechaSubida;

    public MaterialCurso() {}

    public MaterialCurso(Curso curso, String nombreArchivo, String rutaArchivo, String fechaSubida) {
        this.curso = curso;
        this.nombreArchivo = nombreArchivo;
        this.rutaArchivo = rutaArchivo;
        this.fechaSubida = fechaSubida;
    }

    public Integer getIdMaterial() { 
        return idMaterial; 
    }
    public void setIdMaterial(Integer idMaterial) { 
        this.idMaterial = idMaterial; 
    }
    public Curso getCurso() { 
        return curso; 
    }
    public void setCurso(Curso curso) { 
        this.curso = curso; 
    }
    public String getNombreArchivo() { 
        return nombreArchivo; 
    }
    public void setNombreArchivo(String nombreArchivo) { 
        this.nombreArchivo = nombreArchivo; 
    }
    public String getRutaArchivo() { 
        return rutaArchivo; 
    }
    public void setRutaArchivo(String rutaArchivo) { 
        this.rutaArchivo = rutaArchivo; 
    }
    public String getFechaSubida() { 
        return fechaSubida; 
    }
    public void setFechaSubida(String fechaSubida) { 
        this.fechaSubida = fechaSubida; 
    }
}
