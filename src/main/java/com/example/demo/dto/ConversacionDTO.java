package com.example.demo.dto;

import java.time.LocalDateTime;

public class ConversacionDTO {

    private Integer idConversacion;
    private Integer idOtroUsuario;
    private String nombreOtroUsuario;
    private String rolOtroUsuario;
    private LocalDateTime fechaCreacion;
    private Long mensajesNoLeidos;

    public ConversacionDTO() {
    }

    public ConversacionDTO(
            Integer idConversacion,
            Integer idOtroUsuario,
            String nombreOtroUsuario,
            String rolOtroUsuario,
            LocalDateTime fechaCreacion,
            Long mensajesNoLeidos) {

        this.idConversacion = idConversacion;
        this.idOtroUsuario = idOtroUsuario;
        this.nombreOtroUsuario = nombreOtroUsuario;
        this.rolOtroUsuario = rolOtroUsuario;
        this.fechaCreacion = fechaCreacion;
        this.mensajesNoLeidos = mensajesNoLeidos;
    }

    public Integer getIdConversacion() {
        return idConversacion;
    }

    public void setIdConversacion(Integer idConversacion) {
        this.idConversacion = idConversacion;
    }

    public Integer getIdOtroUsuario() {
        return idOtroUsuario;
    }

    public void setIdOtroUsuario(Integer idOtroUsuario) {
        this.idOtroUsuario = idOtroUsuario;
    }

    public String getNombreOtroUsuario() {
        return nombreOtroUsuario;
    }

    public void setNombreOtroUsuario(String nombreOtroUsuario) {
        this.nombreOtroUsuario = nombreOtroUsuario;
    }

    public String getRolOtroUsuario() {
        return rolOtroUsuario;
    }

    public void setRolOtroUsuario(String rolOtroUsuario) {
        this.rolOtroUsuario = rolOtroUsuario;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Long getMensajesNoLeidos() {
        return mensajesNoLeidos;
    }

    public void setMensajesNoLeidos(Long mensajesNoLeidos) {
        this.mensajesNoLeidos = mensajesNoLeidos;
    }
}