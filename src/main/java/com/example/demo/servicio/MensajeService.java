
package com.example.demo.servicio;

import com.example.demo.dto.ContactoMensajeDTO;
import com.example.demo.modelo.Conversacion;
import com.example.demo.modelo.Mensaje;
import com.example.demo.modelo.Usuario;
import com.example.demo.repositorio.ConversacionRepository;
import com.example.demo.repositorio.MensajeRepository;
import com.example.demo.repositorio.UsuarioRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class MensajeService {

        private final ConversacionRepository conversacionRepository;
        private final MensajeRepository mensajeRepository;
        private final UsuarioRepository usuarioRepository;

        // Inyección de dependencias
        public MensajeService(
                        ConversacionRepository conversacionRepository,
                        MensajeRepository mensajeRepository,
                        UsuarioRepository usuarioRepository) {

                this.conversacionRepository = conversacionRepository;
                this.mensajeRepository = mensajeRepository;
                this.usuarioRepository = usuarioRepository;
        }

        // ==================================================
        // 1. OBTENER O CREAR UNA CONVERSACIÓN
        // ==================================================

        public Conversacion obtenerOCrearConversacion(
                        Integer idUsuarioA,
                        Integer idUsuarioB) {

                if (idUsuarioA == null || idUsuarioB == null) {
                        throw new IllegalArgumentException(
                                        "Los usuarios deben ser válidos.");
                }

                if (idUsuarioA.equals(idUsuarioB)) {
                        throw new IllegalArgumentException(
                                        "No puedes iniciar una conversación contigo mismo.");
                }

                Usuario usuarioA = obtenerUsuarioActivo(idUsuarioA);
                Usuario usuarioB = obtenerUsuarioActivo(idUsuarioB);

                validarPermisoComunicacion(usuarioA, usuarioB);

                // Ordenar IDs para que la conversación
                // siempre se almacene en el mismo orden
                Integer menorId = Math.min(idUsuarioA, idUsuarioB);
                Integer mayorId = Math.max(idUsuarioA, idUsuarioB);

                // Buscar conversación existente
                var existente = conversacionRepository
                                .buscarConversacion(menorId, mayorId);

                if (existente.isPresent()) {
                        return existente.get();
                }

                // Crear nueva conversación
                Usuario usuario1 = obtenerUsuarioActivo(menorId);
                Usuario usuario2 = obtenerUsuarioActivo(mayorId);

                Conversacion nueva = new Conversacion();

                nueva.setUsuario1(usuario1);
                nueva.setUsuario2(usuario2);
                nueva.setFechaCreacion(LocalDateTime.now());

                try {
                        return conversacionRepository.saveAndFlush(nueva);

                } catch (DataIntegrityViolationException ex) {

                        // Si otra petición creó la misma conversación
                        // recuperamos la que ya existe
                        return conversacionRepository
                                        .buscarConversacion(menorId, mayorId)
                                        .orElseThrow(() -> ex);
                }
        }

        // ==================================================
        // 2. ENVIAR UN MENSAJE
        // ==================================================

        public Mensaje enviarMensaje(
                        Integer idConversacion,
                        Integer idRemitente,
                        String contenido) {

                if (contenido == null || contenido.isBlank()) {
                        throw new IllegalArgumentException(
                                        "El mensaje no puede estar vacío.");
                }

                Usuario remitente = obtenerUsuarioActivo(idRemitente);

                Conversacion conversacion = obtenerConversacion(idConversacion);

                // Comprobar que el remitente participe
                validarParticipante(conversacion, idRemitente);

                // Recuperar al destinatario
                Usuario destinatario = obtenerDestinatario(
                                conversacion,
                                idRemitente);

                // Comprobar reglas de comunicación
                validarPermisoComunicacion(
                                remitente,
                                destinatario);

                Mensaje mensaje = new Mensaje();

                mensaje.setConversacion(conversacion);
                mensaje.setRemitente(remitente);
                mensaje.setContenido(contenido.trim());
                mensaje.setFechaEnvio(LocalDateTime.now());
                mensaje.setLeido(false);

                return mensajeRepository.save(mensaje);
        }

        // ==================================================
        // 3. OBTENER HISTORIAL
        // ==================================================

        @Transactional(readOnly = true)
        public List<Mensaje> obtenerHistorial(
                        Integer idConversacion,
                        Integer idUsuario) {

                Conversacion conversacion = obtenerConversacion(idConversacion);

                validarParticipante(conversacion, idUsuario);

                return mensajeRepository.listarMensajesConversacion(
                                idConversacion);
        }

        // ==================================================
        // 4. OBTENER CONVERSACIONES DEL USUARIO
        // ==================================================

        @Transactional(readOnly = true)
        public List<Conversacion> obtenerConversacionesUsuario(
                        Integer idUsuario) {

                obtenerUsuarioActivo(idUsuario);

                return conversacionRepository
                                .listarConversacionesUsuario(idUsuario);
        }

        // ==================================================
        // 5. CONTAR MENSAJES NO LEÍDOS
        // ==================================================

        @Transactional(readOnly = true)
        public Long contarNoLeidos(
                        Integer idConversacion,
                        Integer idUsuario) {

                Conversacion conversacion = obtenerConversacion(idConversacion);

                validarParticipante(conversacion, idUsuario);

                return mensajeRepository.contarMensajesNoLeidos(
                                idConversacion,
                                idUsuario);
        }

        // ==================================================
        // 6. MARCAR MENSAJES COMO LEÍDOS
        // ==================================================

        public int marcarComoLeidos(
                        Integer idConversacion,
                        Integer idUsuario) {

                Conversacion conversacion = obtenerConversacion(idConversacion);

                validarParticipante(conversacion, idUsuario);

                return mensajeRepository.marcarMensajesLeidos(
                                idConversacion,
                                idUsuario);
        }

        // ==================================================
        // 7. OBTENER CONTACTOS
        // ==================================================

        @Transactional(readOnly = true)
        public List<ContactoMensajeDTO> obtenerContactos(
                        Integer idUsuarioActual) {

                Usuario usuario = obtenerUsuarioActivo(
                                idUsuarioActual);

                String rol = usuario.getRol();

                // ----------------------------------------------
                // CONTACTOS DEL ESTUDIANTE
                // ----------------------------------------------

                if ("Estudiante".equalsIgnoreCase(rol)) {

                        if (usuario.getSeccion() == null) {
                                throw new IllegalArgumentException(
                                                "El estudiante no tiene sección asignada.");
                        }

                        List<Usuario> companeros = usuarioRepository.buscarCompanerosActivos(
                                        usuario.getSeccion().getIdSeccion(),
                                        idUsuarioActual);

                        List<Usuario> docentes = usuarioRepository.buscarDocentesActivos();

                        // Lista independiente para combinar resultados
                        List<Usuario> contactos = new ArrayList<>();

                        contactos.addAll(companeros);
                        contactos.addAll(docentes);

                        return contactos.stream()
                                        .map(this::convertirContacto)
                                        .toList();
                }

                // ----------------------------------------------
                // CONTACTOS DEL DOCENTE
                // ----------------------------------------------

                if ("Docente".equalsIgnoreCase(rol)) {

                        if (usuario.getSeccion() == null) {
                                throw new IllegalArgumentException(
                                                "El docente no tiene sección asignada.");
                        }

                        List<Usuario> estudiantes = usuarioRepository
                                        .buscarEstudiantesActivosPorSeccion(
                                                        usuario.getSeccion()
                                                                        .getIdSeccion());

                        return estudiantes.stream()
                                        .map(this::convertirContacto)
                                        .toList();
                }

                throw new IllegalArgumentException(
                                "Este usuario no puede acceder a la mensajería.");
        }

        // Convertir usuario en contacto DTO
        private ContactoMensajeDTO convertirContacto(
                        Usuario usuario) {

                return new ContactoMensajeDTO(
                                usuario.getIdUsuario(),
                                usuario.getNombre(),
                                usuario.getRol(),
                                usuario.getCodigo());
        }

        // ==================================================
        // 8. MÉTODOS AUXILIARES
        // ==================================================

        // Obtener usuario activo
        private Usuario obtenerUsuarioActivo(
                        Integer idUsuario) {

                if (idUsuario == null) {
                        throw new IllegalArgumentException(
                                        "El usuario no es válido.");
                }

                Usuario usuario = usuarioRepository.findById(idUsuario)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "El usuario no existe."));

                if (usuario.getEstado() == null
                                || !"ACTIVO".equalsIgnoreCase(
                                                usuario.getEstado())) {

                        throw new IllegalArgumentException(
                                        "El usuario no se encuentra activo.");
                }

                return usuario;
        }

        // Obtener conversación
        private Conversacion obtenerConversacion(
                        Integer idConversacion) {

                return conversacionRepository
                                .findById(idConversacion)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "La conversación no existe."));
        }

        // Verificar que el usuario pertenezca a la conversación
        private void validarParticipante(
                        Conversacion conversacion,
                        Integer idUsuario) {

                Integer id1 = conversacion.getUsuario1()
                                .getIdUsuario();

                Integer id2 = conversacion.getUsuario2()
                                .getIdUsuario();

                if (!idUsuario.equals(id1)
                                && !idUsuario.equals(id2)) {

                        throw new IllegalArgumentException(
                                        "No tienes permiso para acceder "
                                                        + "a esta conversación.");
                }
        }

        // Obtener destinatario
        private Usuario obtenerDestinatario(
                        Conversacion conversacion,
                        Integer idRemitente) {

                if (conversacion.getUsuario1()
                                .getIdUsuario()
                                .equals(idRemitente)) {

                        return conversacion.getUsuario2();
                }

                return conversacion.getUsuario1();
        }

        // ==================================================
        // 9. VALIDAR PERMISOS DE COMUNICACIÓN
        // ==================================================

        private void validarPermisoComunicacion(
                        Usuario usuarioA,
                        Usuario usuarioB) {

                if (usuarioA == null || usuarioB == null) {
                        throw new IllegalArgumentException(
                                        "Los usuarios no son válidos.");
                }

                String rolA = usuarioA.getRol();
                String rolB = usuarioB.getRol();

                if (rolA == null || rolB == null) {
                        throw new IllegalArgumentException(
                                        "Los usuarios no tienen un rol válido.");
                }

                boolean sonEstudiantes = "Estudiante".equalsIgnoreCase(rolA)
                                && "Estudiante".equalsIgnoreCase(rolB);

                boolean esEstudianteDocente = ("Estudiante".equalsIgnoreCase(rolA)
                                && "Docente".equalsIgnoreCase(rolB))
                                ||
                                ("Docente".equalsIgnoreCase(rolA)
                                                && "Estudiante".equalsIgnoreCase(rolB));

                // ----------------------------------------------
                // ESTUDIANTE CON ESTUDIANTE
                // ----------------------------------------------

                if (sonEstudiantes) {

                        if (usuarioA.getSeccion() == null
                                        || usuarioB.getSeccion() == null) {

                                throw new IllegalArgumentException(
                                                "Ambos estudiantes deben tener "
                                                                + "una sección asignada.");
                        }

                        Integer seccionA = usuarioA.getSeccion().getIdSeccion();

                        Integer seccionB = usuarioB.getSeccion().getIdSeccion();

                        if (!seccionA.equals(seccionB)) {

                                throw new IllegalArgumentException(
                                                "Solo puedes comunicarte con "
                                                                + "estudiantes de tu misma sección.");
                        }

                        return;
                }

                // ----------------------------------------------
                // ESTUDIANTE CON DOCENTE
                // ----------------------------------------------

                if (esEstudianteDocente) {
                        return;
                }

                throw new IllegalArgumentException(
                                "No está permitida la comunicación "
                                                + "entre estos usuarios.");
        }
}
