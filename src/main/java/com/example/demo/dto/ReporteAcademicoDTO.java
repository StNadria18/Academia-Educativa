package com.example.demo.dto;

public class ReporteAcademicoDTO {
    private String curso;
    private String docente;
    private Double notaFinal;
    private Long asistencias;
    private Long faltas;

    public ReporteAcademicoDTO(String curso, String docente, Double notaFinal, Long asistencias, Long faltas) {
        this.curso = curso;
        this.docente = docente;
        this.notaFinal = notaFinal != null ? notaFinal : 0.0;
        this.asistencias = asistencias != null ? asistencias : 0L;
        this.faltas = faltas != null ? faltas : 0L;
    }

    public String getCurso() { 
        return curso; 
    }
    public String getDocente() { 
        return docente; 
    }
    public Double getNotaFinal() { 
        return notaFinal; 
    }
    public Long getAsistencias() { 
        return asistencias; 
    }
    public Long getFaltas() { 
        return faltas; 
    }
}
