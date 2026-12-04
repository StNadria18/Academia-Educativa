package com.example.demo.dto;

public class AlumnoDetalleDTO {
    private String codigo;
    private String nombre;
    private String correo;
    private String seccion;
    private String estado;

    public AlumnoDetalleDTO(String codigo, String nombre, String correo, String seccion, String estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
        this.seccion = seccion;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getSeccion() {
        return seccion;
    }

    public String getEstado() {
        return estado;
    }
}
