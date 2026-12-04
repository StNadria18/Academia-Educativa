package com.example.demo.dto;

public class RegistroDocenteDTO {
    private Integer idAlumno;
    private String codigo;
    private String nombre;
    private String estado;
    private String curso;
    private Double nota1;
    private Double nota2;
    private Double nota3;
    private Double notaFinal;

    // Constructor de 6 parámetros (usado en asistencias)
    public RegistroDocenteDTO(Integer idAlumno, String codigo, String nombre, String estado, String curso, Double notaFinal) {
        this.idAlumno = idAlumno;
        this.codigo = codigo;
        this.nombre = nombre;
        this.estado = estado;
        this.curso = curso;
        this.notaFinal = notaFinal;
    }

    // Constructor de 9 parámetros (usado en calificaciones con Nota 1, Nota 2, Nota 3 y Promedio)
    public RegistroDocenteDTO(Integer idAlumno, String codigo, String nombre, String estado, String curso,
                              Double nota1, Double nota2, Double nota3, Double notaFinal) {
        this.idAlumno = idAlumno;
        this.codigo = codigo;
        this.nombre = nombre;
        this.estado = estado;
        this.curso = curso;
        this.nota1 = nota1;
        this.nota2 = nota2;
        this.nota3 = nota3;
        this.notaFinal = notaFinal;
    }

    public Integer getIdAlumno() { 
        return idAlumno; 
    }
    public void setIdAlumno(Integer idAlumno) { 
        this.idAlumno = idAlumno; 
    }
    public String getCodigo() { 
        return codigo; 
    }
    public void setCodigo(String codigo) { 
        this.codigo = codigo; 
    }
    public String getNombre() {
         return nombre; 
        }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }
    public String getEstado() { 
        return estado; 
    }
    public void setEstado(String estado) { 
        this.estado = estado; 
    }
    public String getCurso() { 
        return curso; 
    }
    public void setCurso(String curso) { 
        this.curso = curso; 
    }
    public Double getNota1() { 
        return nota1; 
    }
    public void setNota1(Double nota1) { 
        this.nota1 = nota1; 
    }
    public Double getNota2() { 
        return nota2; 
    }
    public void setNota2(Double nota2) { 
        this.nota2 = nota2; 
    }
    public Double getNota3() { 
        return nota3;
    }
    public void setNota3(Double nota3) { 
        this.nota3 = nota3;
    }
    public Double getNotaFinal() { 
        return notaFinal; 
    }
    public void setNotaFinal(Double notaFinal) { 
        this.notaFinal = notaFinal; 
    }
}