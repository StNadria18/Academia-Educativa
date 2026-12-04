package com.example.demo.dto;

import java.time.LocalDateTime;

public class MensajeDTO {

    private Integer idMensaje;
    private Integer idRemitente;
    private String nombreRemitente;
    private String contenido;
    private LocalDateTime fechaEnvio;
    private Boolean leido;

    public MensajeDTO(Integer idMensaje, Integer idRemitente, String nombreRemitente, String contenido,
            LocalDateTime fechaEnvio, Boolean leido) {
        this.idMensaje = idMensaje;
        this.idRemitente = idRemitente;
        this.nombreRemitente = nombreRemitente;
        this.contenido = contenido;
        this.fechaEnvio = fechaEnvio;
        this.leido = leido;
    }

    public Integer getIdMensaje() {
        return idMensaje;
    }

    public void setIdMensaje(Integer idMensaje) {
        this.idMensaje = idMensaje;
    }

    public Integer getIdRemitente() {
        return idRemitente;
    }

    public void setIdRemitente(Integer idRemitente) {
        this.idRemitente = idRemitente;
    }

    public String getNombreRemitente() {
        return nombreRemitente;
    }

    public void setNombreRemitente(String nombreRemitente) {
        this.nombreRemitente = nombreRemitente;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public Boolean getLeido() {
        return leido;
    }

    public void setLeido(Boolean leido) {
        this.leido = leido;
    }

}
