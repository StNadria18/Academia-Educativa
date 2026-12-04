
package com.example.demo.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.modelo.Conversacion;

public interface ConversacionRepository extends JpaRepository<Conversacion, Integer> {

   // Buscar una conversación entre dos usuarios
   @Query("""
             SELECT c FROM Conversacion c
             WHERE c.usuario1.idUsuario = :idUsuario1
               AND c.usuario2.idUsuario = :idUsuario2
         """)
   Optional<Conversacion> buscarConversacion(
         @Param("idUsuario1") Integer idUsuario1,
         @Param("idUsuario2") Integer idUsuario2);

   // Obtener todas las conversaciones de un usuario
   @Query("""
             SELECT c FROM Conversacion c
             JOIN FETCH c.usuario1
             JOIN FETCH c.usuario2
             WHERE c.usuario1.idUsuario = :idUsuario
                OR c.usuario2.idUsuario = :idUsuario
             ORDER BY c.fechaCreacion DESC
         """)
   List<Conversacion> listarConversacionesUsuario(
         @Param("idUsuario") Integer idUsuario);
}
