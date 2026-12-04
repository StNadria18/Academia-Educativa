
package com.example.demo.dto;

public class ContactoMensajeDTO {

    private Integer idUsuario;
    private String nombre;
    private String rol;
    private String codigo;

    public ContactoMensajeDTO(
            Integer idUsuario,
            String nombre,
            String rol,
            String codigo) {

        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.rol = rol;
        this.codigo = codigo;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public String getCodigo() {
        return codigo;
    }
}
