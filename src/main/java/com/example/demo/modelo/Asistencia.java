package com.example.demo.modelo;

import java.io.Serializable;
import java.time.LocalDate;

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
@Table(name = "asistencias")
public class Asistencia implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asistencia")
    private Integer idAsistencia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_alumno")
    private Usuario alumno;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_curso")
    private Curso curso;

    private LocalDate fecha = LocalDate.now();
    private String estado; // "asistio" o "no-asistio"

    public Asistencia() {
    }

    public Asistencia(Usuario alumno, Curso curso, LocalDate fecha, String estado) {
        this.alumno = alumno;
        this.curso = curso;
        this.fecha = fecha;
        this.estado = estado;
    }

    // Getters y Setters JPA
    public Integer getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(Integer idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public Usuario getAlumno() {
        return alumno;
    }

    public void setAlumno(Usuario alumno) {
        this.alumno = alumno;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // MÉTODOS DE COMPATIBILIDAD CON LA PLANTILLA docente-asistencias
    public String getCodigoEstudiante() {
        return (alumno != null) ? alumno.getCodigo() : "S/C";
    }

    public String getNombres() {
        return (alumno != null) ? alumno.getNombre() : "Alumno";
    }

    public String getApellidos() {
        return ""; // Si tu nombre completo viene en un solo campo
    }

    public String getNombreCurso() {
        return (curso != null) ? curso.getNombreCurso() : "Curso General";
    }
}