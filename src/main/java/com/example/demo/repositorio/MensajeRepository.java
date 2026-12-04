package com.example.demo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.modelo.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Integer> {
    // Obtener el historial de mensajes de una conversación
    @Query("""
                SELECT m FROM Mensaje m
                WHERE m.conversacion.idConversacion = :idConversacion
                ORDER BY m.fechaEnvio ASC, m.idMensaje ASC
            """)
    List<Mensaje> listarMensajesConversacion(
            @Param("idConversacion") Integer idConversacion);

    // Contar mensajes no leídos recibidos por un usuario
    @Query("""
                SELECT COUNT(m) FROM Mensaje m
                WHERE m.conversacion.idConversacion = :idConversacion
                  AND m.remitente.idUsuario <> :idUsuario
                  AND m.leido = false
            """)
    Long contarMensajesNoLeidos(
            @Param("idConversacion") Integer idConversacion,
            @Param("idUsuario") Integer idUsuario);

    // Marcar como leídos los mensajes que el usuario ha recibido
    @Modifying
    @Query("""
                UPDATE Mensaje m
                SET m.leido = true
                WHERE m.conversacion.idConversacion = :idConversacion
                  AND m.remitente.idUsuario <> :idUsuario
                  AND m.leido = false
            """)
    int marcarMensajesLeidos(
            @Param("idConversacion") Integer idConversacion,
            @Param("idUsuario") Integer idUsuario);

}
