package com.example.demo.modelo;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "cursos")
public class Curso implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curso")
    private Integer idCurso;

    @Column(name = "codigo_curso", unique = true)
    private String codigoCurso;

    @Column(name = "nombre_curso")
    private String nombreCurso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_docente")
    private Usuario docente;

    // Campos auxiliares con @Transient para compatibilidad con las vistas de estudiante
    @Transient
    private Double notaFinal = 16.0;

    @Transient
    private Integer inasistencias = 1;

    @Transient
    private Integer asistencias = 8;

    @Transient
    private Double notaini = 15.0;

    @Transient
    private Double notadou = 17.0;

    public Curso() {}

    public Curso(Integer idCurso, String codigoCurso, String nombreCurso, Usuario docente) {
        this.idCurso = idCurso;
        this.codigoCurso = codigoCurso;
        this.nombreCurso = nombreCurso;
        this.docente = docente;
    }

    // Getters y Setters de los campos persistentes
    public Integer getIdCurso() { 
        return idCurso; 
    }
    public void setIdCurso(Integer idCurso) { 
        this.idCurso = idCurso; 
    }

    public String getCodigoCurso() { return codigoCurso; }
    public void setCodigoCurso(String codigoCurso) { 
        this.codigoCurso = codigoCurso; 
    }

    public String getNombreCurso() { 
        return nombreCurso; 
    }
    public void setNombreCurso(String nombreCurso) { 
        this.nombreCurso = nombreCurso; 
    }

    // Devuelve el nombre del docente como texto para las expresiones ${c.docente}
    public String getDocente() { 
        return (docente != null) ? docente.getNombre() : "Docente Asignado"; 
    }

    public void setDocente(Usuario docente) { 
        this.docente = docente; 
    }

    // Getters y Setters de los campos requeridos por Thymeleaf
    public Double getNotaFinal() { 
        return notaFinal; 
    }
    public void setNotaFinal(Double notaFinal) { 
        this.notaFinal = notaFinal; 
    }

    public Integer getInasistencias() { 
        return inasistencias; 
    }
    public void setInasistencias(Integer inasistencias) {
         this.inasistencias = inasistencias; 
    }

    public Integer getAsistencias() {
        return asistencias; 
    }
    public void setAsistencias(Integer asistencias) { 
        this.asistencias = asistencias; 
    }

    public Double getNotaini() { 
        return notaini; 
    }
    public void setNotaini(Double notaini) { 
        this.notaini = notaini; 
    }

    public Double getNotadou() { 
        return notadou; 
    }
    public void setNotadou(Double notadou) { 
        this.notadou = notadou; 
    }
}