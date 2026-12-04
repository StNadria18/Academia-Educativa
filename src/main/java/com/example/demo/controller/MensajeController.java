
package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ContactoMensajeDTO;
import com.example.demo.dto.ConversacionDTO;
import com.example.demo.dto.CrearConversacionDTO;
import com.example.demo.dto.EnviarMensajeDTO;
import com.example.demo.dto.MensajeDTO;

import com.example.demo.modelo.Conversacion;
import com.example.demo.modelo.Mensaje;
import com.example.demo.modelo.Usuario;

import com.example.demo.servicio.MensajeService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/mensajes")
public class MensajeController {

    private final MensajeService mensajeService;

    public MensajeController(MensajeService mensajeService) {
        this.mensajeService = mensajeService;
    }

    // ==================================================
    // 1. OBTENER CONTACTOS
    // ==================================================

    @GetMapping("/contactos")
    public ResponseEntity<?> obtenerContactos(HttpSession session) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        try {

            List<ContactoMensajeDTO> contactos =
                    mensajeService.obtenerContactos(
                            usuario.getIdUsuario());

            return ResponseEntity.ok(contactos);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 2. OBTENER CONVERSACIONES
    // ==================================================

    @GetMapping("/conversaciones")
    public ResponseEntity<?> obtenerConversaciones(
            HttpSession session) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        try {

            List<Conversacion> conversaciones =
                    mensajeService.obtenerConversacionesUsuario(
                            usuario.getIdUsuario());

            List<ConversacionDTO> resultado =
                    conversaciones.stream()
                            .map(c -> convertirConversacion(
                                    c,
                                    usuario.getIdUsuario()))
                            .toList();

            return ResponseEntity.ok(resultado);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 3. CREAR O RECUPERAR CONVERSACIÓN
    // ==================================================

    @PostMapping("/conversaciones")
    public ResponseEntity<?> crearConversacion(
            HttpSession session,
            @RequestBody CrearConversacionDTO solicitud) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        if (solicitud == null
                || solicitud.getIdDestinatario() == null) {

            return ResponseEntity.badRequest()
                    .body("Debes seleccionar un destinatario.");
        }

        try {

            Conversacion conversacion =
                    mensajeService.obtenerOCrearConversacion(
                            usuario.getIdUsuario(),
                            solicitud.getIdDestinatario());

            ConversacionDTO dto = convertirConversacion(
                    conversacion,
                    usuario.getIdUsuario());

            return ResponseEntity.ok(dto);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 4. OBTENER HISTORIAL
    // ==================================================

    @GetMapping("/conversaciones/{idConversacion}/mensajes")
    public ResponseEntity<?> obtenerHistorial(
            @PathVariable Integer idConversacion,
            HttpSession session) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        try {

            List<Mensaje> mensajes =
                    mensajeService.obtenerHistorial(
                            idConversacion,
                            usuario.getIdUsuario());

            List<MensajeDTO> resultado =
                    mensajes.stream()
                            .map(this::convertirMensaje)
                            .toList();

            return ResponseEntity.ok(resultado);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 5. ENVIAR MENSAJE
    // ==================================================

    @PostMapping("/conversaciones/{idConversacion}/mensajes")
    public ResponseEntity<?> enviarMensaje(
            @PathVariable Integer idConversacion,
            HttpSession session,
            @RequestBody EnviarMensajeDTO solicitud) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        if (solicitud == null
                || solicitud.getContenido() == null
                || solicitud.getContenido().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("El mensaje no puede estar vacío.");
        }

        try {

            Mensaje mensaje =
                    mensajeService.enviarMensaje(
                            idConversacion,
                            usuario.getIdUsuario(),
                            solicitud.getContenido());

            return ResponseEntity.ok(
                    convertirMensaje(mensaje));

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 6. CONTAR MENSAJES NO LEÍDOS
    // ==================================================

    @GetMapping("/conversaciones/{idConversacion}/no-leidos")
    public ResponseEntity<?> contarNoLeidos(
            @PathVariable Integer idConversacion,
            HttpSession session) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        try {

            Long cantidad =
                    mensajeService.contarNoLeidos(
                            idConversacion,
                            usuario.getIdUsuario());

            return ResponseEntity.ok(cantidad);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 7. MARCAR MENSAJES COMO LEÍDOS
    // ==================================================

    @PutMapping("/conversaciones/{idConversacion}/leidos")
    public ResponseEntity<?> marcarLeidos(
            @PathVariable Integer idConversacion,
            HttpSession session) {

        Usuario usuario = obtenerUsuarioSesion(session);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Debes iniciar sesión.");
        }

        try {

            int cantidad =
                    mensajeService.marcarComoLeidos(
                            idConversacion,
                            usuario.getIdUsuario());

            return ResponseEntity.ok(cantidad);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // ==================================================
    // 8. RECUPERAR USUARIO DE SESIÓN
    // ==================================================

    private Usuario obtenerUsuarioSesion(
            HttpSession session) {

        Object objeto = session.getAttribute(
                "usuarioLogueado");

        if (!(objeto instanceof Usuario)) {
            return null;
        }

        Usuario usuario = (Usuario) objeto;

        if (usuario.getRol() == null) {
            return null;
        }

        if (!"Estudiante".equalsIgnoreCase(
                usuario.getRol())
                && !"Docente".equalsIgnoreCase(
                        usuario.getRol())) {

            return null;
        }

        if (usuario.getEstado() == null
                || !"ACTIVO".equalsIgnoreCase(
                        usuario.getEstado())) {

            return null;
        }

        return usuario;
    }

    // ==================================================
    // 9. CONVERTIR MENSAJE A DTO
    // ==================================================

    private MensajeDTO convertirMensaje(
            Mensaje mensaje) {

        return new MensajeDTO(
                mensaje.getIdMensaje(),
                mensaje.getRemitente().getIdUsuario(),
                mensaje.getRemitente().getNombre(),
                mensaje.getContenido(),
                mensaje.getFechaEnvio(),
                mensaje.getLeido());
    }

    // ==================================================
    // 10. CONVERTIR CONVERSACIÓN A DTO
    // ==================================================

    private ConversacionDTO convertirConversacion(
            Conversacion conversacion,
            Integer idUsuarioActual) {

        Usuario otroUsuario;

        if (conversacion.getUsuario1()
                .getIdUsuario()
                .equals(idUsuarioActual)) {

            otroUsuario = conversacion.getUsuario2();

        } else {

            otroUsuario = conversacion.getUsuario1();
        }

        Long noLeidos = mensajeService.contarNoLeidos(
                conversacion.getIdConversacion(),
                idUsuarioActual);

        return new ConversacionDTO(
                conversacion.getIdConversacion(),
                otroUsuario.getIdUsuario(),
                otroUsuario.getNombre(),
                otroUsuario.getRol(),
                conversacion.getFechaCreacion(),
                noLeidos);
    }
}
