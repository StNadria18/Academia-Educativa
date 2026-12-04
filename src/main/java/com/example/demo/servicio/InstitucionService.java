package com.example.demo.servicio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.AlumnoDetalleDTO;
import com.example.demo.dto.RegistroDocenteDTO;
import com.example.demo.modelo.Asistencia;
import com.example.demo.modelo.Calificacion;
import com.example.demo.modelo.Curso;
import com.example.demo.modelo.Nota;
import com.example.demo.modelo.Seccion;
import com.example.demo.modelo.Usuario;
import com.example.demo.repositorio.AsistenciaRepository;
import com.example.demo.repositorio.CursoRepository;
import com.example.demo.repositorio.MaterialCursoRepository;
import com.example.demo.repositorio.NotaRepository;
import com.example.demo.repositorio.SeccionRepository;
import com.example.demo.repositorio.UsuarioRepository;

@Service
public class InstitucionService {

    private final UsuarioRepository usuarioRepo;
    private final SeccionRepository seccionRepo;
    private final CursoRepository cursoRepo;
    private final NotaRepository notaRepo;
    private final AsistenciaRepository asistenciaRepo;
    private final MaterialCursoRepository materialRepo;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwordEncoder =
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

    // Lista en memoria para calificaciones y respaldo de cursos/asistencias
    private final List<Calificacion> calificaciones = new ArrayList<>();
    private final List<Curso> cursosFallback = new ArrayList<>();

    public InstitucionService(UsuarioRepository usuarioRepo, SeccionRepository seccionRepo,
            CursoRepository cursoRepo, NotaRepository notaRepo,
            AsistenciaRepository asistenciaRepo, MaterialCursoRepository materialRepo) {
        this.usuarioRepo = usuarioRepo;
        this.seccionRepo = seccionRepo;
        this.cursoRepo = cursoRepo;
        this.notaRepo = notaRepo;
        this.asistenciaRepo = asistenciaRepo;
        this.materialRepo = materialRepo;

        // Datos semilla para calificaciones de entregas docentes
        calificaciones.add(new Calificacion("144826", "Pedro Sanches Rojas", 1, "Trabajo_Semana_1.pdf", "PDF", "2.4 MB",
                "10/09/2026", "Entregada", 18.0));
        calificaciones.add(new Calificacion("144826", "Pedro Sanches Rojas", 2, "Evidencia_actividad.png", "Imagen",
                "1.8 MB", "17/09/2026", "Entregada", 17.0));
        calificaciones.add(new Calificacion("144826", "Pedro Sanches Rojas", 2, "Informe_Semana_2.docx", "Documento",
                "820 KB", "18/09/2026", "Entregada", 18.0));
        calificaciones.add(new Calificacion("144826", "Pedro Sanches Rojas", 3, "Proyecto_Semana_3.pdf", "PDF",
                "4.2 MB", "24/09/2026", "Pendiente de calificar", null));

        // Cursos semilla por si la tabla de BDD aún no tiene registros
        Curso c1 = new Curso();
        c1.setCodigoCurso("C001");
        c1.setNombreCurso("Aritmética");
        Curso c2 = new Curso();
        c2.setCodigoCurso("C002");
        c2.setNombreCurso("Comunicación");
        Curso c3 = new Curso();
        c3.setCodigoCurso("C003");
        c3.setNombreCurso("Historia");
        cursosFallback.add(c1);
        cursosFallback.add(c2);
        cursosFallback.add(c3);
    }

    // ==========================================
    // 1. AUTENTICACIÓN
    // ==========================================
    public Usuario autenticar(String correo, String pass, String rol) {
        return usuarioRepo.findAll().stream()
                .filter(u -> u.getCorreo().equalsIgnoreCase(correo)
                        && u.getRol().equalsIgnoreCase(rol)
                        && "ACTIVO".equalsIgnoreCase(u.getEstado())
                        && (u.getContrasena().equals(pass) || passwordEncoder.matches(pass, u.getContrasena())))
                .findFirst()
                .orElse(null);
    }

    // ==========================================
    // 2. SECCIONES
    // ==========================================
    public List<Seccion> listarSecciones() {
        return seccionRepo.findAll();
    }

    // ==========================================
    // 3. GESTIÓN DE USUARIOS
    // ==========================================
    public List<Usuario> listarUsuarios() {
        return usuarioRepo.findAll();
    }

    public List<Usuario> buscarUsuarios(String criterio) {
        if (criterio == null || criterio.trim().isEmpty())
            return usuarioRepo.findAll();
        return usuarioRepo.findByNombreContainingIgnoreCaseOrRolContainingIgnoreCase(criterio, criterio);
    }

    public Usuario buscarUsuarioPorId(Integer id) {
        return usuarioRepo.findById(id).orElse(null);
    }

    @Transactional
    public String registrarUsuarioCompleto(String dni, String nombreCompleto, String telefono,
                                           String correoInstitucional, String contrasena,
                                           String rol, Integer idSeccion,
                                           List<String> cursosSeleccionados,
                                           EmailService emailService) {
        if (usuarioRepo.existsByDni(dni)) {
            return "ERROR_DNI_DUPLICADO";
        }
        if (usuarioRepo.existsByCorreo(correoInstitucional)) {
            return "ERROR_CORREO_DUPLICADO";
        }
        if ("Docente".equalsIgnoreCase(rol) && idSeccion != null) {
            if (usuarioRepo.existsByRolAndSeccionIdSeccion("Docente", idSeccion)) {
                return "ERROR_DOCENTE_DUPLICADO";
            }
        }
        if ("Docente".equalsIgnoreCase(rol) && (cursosSeleccionados == null || cursosSeleccionados.isEmpty())) {
            return "ERROR_SIN_CURSOS";
        }

        Seccion sec = (idSeccion != null) ? seccionRepo.findById(idSeccion).orElse(null) : null;
        long total = usuarioRepo.count() + 1;
        String prefijo = rol.startsWith("E") ? "E" : (rol.startsWith("D") ? "D" : "U");
        String codigo = String.format("%s%03d", prefijo, total);

        String passEncriptada = passwordEncoder.encode(contrasena);

        Usuario u = new Usuario(codigo, dni, nombreCompleto, telefono, correoInstitucional,
                                passEncriptada, rol, "ACTIVO", sec);
        usuarioRepo.save(u);

        // Si es Docente, registrar exactamente los cursos marcados en MySQL
        if ("Docente".equalsIgnoreCase(rol) && cursosSeleccionados != null) {
            int idx = 1;
            for (String nombreCurso : cursosSeleccionados) {
                String codCurso = "C-" + codigo + "-" + idx++;
                entityManager.createNativeQuery(
                        "INSERT INTO cursos (codigo_curso, nombre_curso, id_docente) VALUES (:cod, :nom, :idDoc)")
                        .setParameter("cod", codCurso)
                        .setParameter("nom", nombreCurso)
                        .setParameter("idDoc", u.getIdUsuario())
                        .executeUpdate();
            }
        }

        boolean correoEnviado = emailService.enviarCorreoBienvenidaRegistro(u, contrasena);
        return correoEnviado ? "OK_CON_CORREO" : "OK_SIN_CORREO";
    }

    @Transactional
    public void alternarEstado(Integer id) {
        usuarioRepo.findById(id).ifPresent(u -> {
            u.setEstado("ACTIVO".equals(u.getEstado()) ? "INACTIVO" : "ACTIVO");
            usuarioRepo.save(u);
        });
    }

    @Transactional
    public boolean eliminarUsuario(Integer id, EmailService emailService) {
        Usuario usuarioAEliminar = usuarioRepo.findById(id).orElse(null);
        if (usuarioAEliminar == null) {
            return false;
        }

        if (usuarioAEliminar.getSeccion() != null) {
            usuarioAEliminar.getSeccion().getNombreSeccion();
        }

        entityManager.createNativeQuery(
                "DELETE FROM mensajes WHERE id_remitente = :id OR id_conversacion IN " +
                "(SELECT id_conversacion FROM conversaciones WHERE id_usuario_1 = :id OR id_usuario_2 = :id)")
                .setParameter("id", id)
                .executeUpdate();

        entityManager.createNativeQuery(
                "DELETE FROM conversaciones WHERE id_usuario_1 = :id OR id_usuario_2 = :id")
                .setParameter("id", id)
                .executeUpdate();

        entityManager.createNativeQuery("DELETE FROM notas WHERE id_alumno = :id")
                .setParameter("id", id)
                .executeUpdate();

        entityManager.createNativeQuery("DELETE FROM asistencias WHERE id_alumno = :id")
                .setParameter("id", id)
                .executeUpdate();

        entityManager.createNativeQuery(
                "DELETE FROM materiales_curso WHERE id_curso IN (SELECT id_curso FROM cursos WHERE id_docente = :id)")
                .setParameter("id", id)
                .executeUpdate();

        entityManager.createNativeQuery("UPDATE cursos SET id_docente = NULL WHERE id_docente = :id")
                .setParameter("id", id)
                .executeUpdate();

        usuarioRepo.deleteById(id);

        return emailService.enviarCorreoEliminacionCuenta(usuarioAEliminar);
    }

    @Transactional
    public String generarTokenRecuperacion(String correo, EmailService emailService) {
        Usuario u = usuarioRepo.findAll().stream()
                .filter(usr -> usr.getCorreo().equalsIgnoreCase(correo.trim()))
                .findFirst()
                .orElse(null);

        if (u == null) {
            return null;
        }

        String token = java.util.UUID.randomUUID().toString();
        u.setResetToken(token);
        u.setTokenExpira(java.time.LocalDateTime.now().plusMinutes(5));
        usuarioRepo.save(u);

        emailService.enviarTokenRecuperacion(u, token);
        return token;
    }

    @Transactional
    public boolean restablecerContrasena(String token, String nuevaClave) {
        Usuario u = validarToken(token);
        if (u == null) return false;

        u.setContrasena(passwordEncoder.encode(nuevaClave));
        u.setResetToken(null);
        u.setTokenExpira(null);
        usuarioRepo.save(u);
        return true;
    }

    public Usuario validarToken(String token) {
        if (token == null || token.isBlank()) return null;
        return usuarioRepo.findAll().stream()
                .filter(u -> token.trim().equals(u.getResetToken())
                        && u.getTokenExpira() != null
                        && u.getTokenExpira().isAfter(java.time.LocalDateTime.now()))
                .findFirst()
                .orElse(null);
    }

    // ==========================================
    // 4. MÉTODOS REQUERIDOS POR WEB CONTROLLER
    // ==========================================
    public List<Curso> listarCursosEstudiante() {
        List<Curso> bd = cursoRepo.findAll();
        return !bd.isEmpty() ? bd : cursosFallback;
    }

    public List<Curso> listarCursosPorSeccionEstudiante(Integer idSeccion) {
        if (idSeccion == null) {
            return java.util.Collections.emptyList();
        }
        return usuarioRepo.findAll().stream()
                .filter(u -> "Docente".equalsIgnoreCase(u.getRol())
                        && "ACTIVO".equalsIgnoreCase(u.getEstado())
                        && u.getSeccion() != null
                        && u.getSeccion().getIdSeccion().equals(idSeccion))
                .findFirst()
                .map(doc -> cursoRepo.findByDocenteIdUsuario(doc.getIdUsuario()))
                .orElse(java.util.Collections.emptyList());
    }

    public List<Asistencia> listarAsistencias(String filtro) {
        List<Asistencia> lista = asistenciaRepo.findAll();
        if (filtro == null || filtro.equalsIgnoreCase("todos") || filtro.isEmpty()) {
            return lista;
        }
        return lista.stream()
                .filter(a -> a.getEstado() != null && a.getEstado().equalsIgnoreCase(filtro))
                .collect(Collectors.toList());
    }

    public List<Asistencia> listarAsistenciasPorAlumno(Integer idAlumno) {
        return asistenciaRepo.findAll().stream()
                .filter(a -> a.getAlumno() != null && a.getAlumno().getIdUsuario().equals(idAlumno))
                .toList();
    }

    @Transactional
    public void actualizarAsistencia(String codigoEstudiante, String nuevoEstado) {
        asistenciaRepo.findAll().stream()
                .filter(a -> a.getAlumno() != null && codigoEstudiante.equals(a.getAlumno().getCodigo()))
                .findFirst()
                .ifPresent(a -> {
                    a.setEstado(nuevoEstado);
                    asistenciaRepo.save(a);
                });
    }

    public List<Calificacion> listarCalificaciones() {
        return calificaciones;
    }

    public void actualizarCalificacion(String codigoEstudiante, int semana, Double nuevaNota) {
        calificaciones.stream()
                .filter(c -> c.getCodigoEstudiante().equals(codigoEstudiante) && c.getSemana() == semana)
                .findFirst()
                .ifPresent(c -> {
                    c.setNota(nuevaNota);
                    c.setEstado("Calificada");
                });
    }

    public long contarUsuariosPorRol(String rol) {
        return usuarioRepo.findByRol(rol).size();
    }

    public long contarAsistencias(String estado) {
        return asistenciaRepo.findAll().stream()
                .filter(a -> a.getEstado() != null && a.getEstado().equalsIgnoreCase(estado))
                .count();
    }

    // ==========================================
    // 5. CONSULTAS MULTITABLA Y CASCADA (RÚBRICA)
    // ==========================================
    public List<AlumnoDetalleDTO> listarAlumnosDTO() {
        return usuarioRepo.listarUsuariosPorRolDTO("Estudiante");
    }

    public List<Usuario> obtenerAlumnosPorSeccion(Integer idSeccion) {
        return usuarioRepo.findEstudiantesBySeccion(idSeccion);
    }

    public List<Curso> obtenerCursosPorDocente(Integer idDocente) {
        return cursoRepo.findByDocenteIdUsuario(idDocente);
    }

    public List<Nota> listarNotasPorAlumno(Integer idAlumno) {
        return notaRepo.findByAlumnoIdUsuario(idAlumno);
    }

    public List<Asistencia> listarAsistenciasPorCurso(Integer idCurso) {
        return asistenciaRepo.findByCursoIdCurso(idCurso);
    }

    public List<RegistroDocenteDTO> listarAlumnosAsistenciaPorFecha(Integer idSeccion, LocalDate fecha) {
        String nombreCurso = usuarioRepo.findAll().stream()
                .filter(u -> "Docente".equalsIgnoreCase(u.getRol())
                        && u.getSeccion() != null
                        && u.getSeccion().getIdSeccion().equals(idSeccion))
                .findFirst()
                .map(doc -> cursoRepo.findByDocenteIdUsuario(doc.getIdUsuario()))
                .filter(cursos -> !cursos.isEmpty())
                .map(cursos -> cursos.get(0).getNombreCurso())
                .orElse("General");

        List<Usuario> alumnos = usuarioRepo.findAll().stream()
                .filter(u -> "Estudiante".equalsIgnoreCase(u.getRol())
                        && "ACTIVO".equalsIgnoreCase(u.getEstado())
                        && u.getSeccion() != null
                        && u.getSeccion().getIdSeccion().equals(idSeccion))
                .toList();

        List<Asistencia> asistenciasFecha = asistenciaRepo.findAll().stream()
                .filter(a -> fecha.equals(a.getFecha()))
                .toList();

        List<RegistroDocenteDTO> lista = new ArrayList<>();
        for (Usuario alum : alumnos) {
            Asistencia reg = asistenciasFecha.stream()
                    .filter(a -> a.getAlumno() != null && a.getAlumno().getIdUsuario().equals(alum.getIdUsuario()))
                    .findFirst()
                    .orElse(null);

            String estadoActual = (reg != null && reg.getEstado() != null) ? reg.getEstado() : "";
            String cursoMostrar = (reg != null && reg.getCurso() != null) ? reg.getCurso().getNombreCurso() : nombreCurso;

            lista.add(new RegistroDocenteDTO(
                    alum.getIdUsuario(),
                    alum.getCodigo(),
                    alum.getNombre(),
                    estadoActual,
                    cursoMostrar,
                    null
            ));
        }
        return lista;
    }

    @Transactional
    public void guardarAsistenciaDocente(Integer idAlumno, Integer idDocente, LocalDate fecha, String estado) {
        Usuario alumno = usuarioRepo.findById(idAlumno).orElseThrow();
        List<Curso> cursosDoc = cursoRepo.findByDocenteIdUsuario(idDocente);
        if (cursosDoc.isEmpty()) {
            throw new IllegalArgumentException("El docente no tiene cursos asignados.");
        }
        Curso cursoPrincipal = cursosDoc.get(0);

        Asistencia asistencia = asistenciaRepo.findAll().stream()
                .filter(a -> a.getAlumno() != null && a.getAlumno().getIdUsuario().equals(idAlumno)
                          && a.getCurso() != null && a.getCurso().getIdCurso().equals(cursoPrincipal.getIdCurso())
                          && a.getFecha() != null && a.getFecha().equals(fecha))
                .findFirst()
                .orElse(new Asistencia());

        asistencia.setAlumno(alumno);
        asistencia.setCurso(cursoPrincipal);
        asistencia.setFecha(fecha);
        asistencia.setEstado(estado);
        asistenciaRepo.save(asistencia);
    }

    public List<RegistroDocenteDTO> listarCalificacionesPorCurso(Integer idCurso, Integer idSeccion) {
        Curso curso = cursoRepo.findById(idCurso).orElseThrow();
        List<Usuario> alumnos = usuarioRepo.findEstudiantesBySeccion(idSeccion);
        List<Nota> notasCurso = notaRepo.findAll().stream()
                .filter(n -> n.getCurso() != null && n.getCurso().getIdCurso().equals(idCurso))
                .toList();

        List<RegistroDocenteDTO> lista = new ArrayList<>();
        for (Usuario alum : alumnos) {
            Nota regNota = notasCurso.stream()
                    .filter(n -> n.getAlumno() != null && n.getAlumno().getIdUsuario().equals(alum.getIdUsuario()))
                    .findFirst()
                    .orElse(null);

            Double n1 = (regNota != null) ? regNota.getNota1() : null;
            Double n2 = (regNota != null) ? regNota.getNota2() : null;
            Double n3 = (regNota != null) ? regNota.getNota3() : null;
            Double nf = (regNota != null) ? regNota.getNotaFinal() : null;

            lista.add(new RegistroDocenteDTO(
                    alum.getIdUsuario(), alum.getCodigo(), alum.getNombre(),
                    null, curso.getNombreCurso(), n1, n2, n3, nf));
        }
        return lista;
    }

   // Guarda Nota 1, Nota 2 y/o Nota 3 sin generar promedio todavía
    @Transactional
    public void guardarCalificacionDocente(Integer idAlumno, Integer idCurso,
                                           Double valorNota1, Double valorNota2, Double valorNota3) {
        if ((valorNota1 != null && (valorNota1 < 0 || valorNota1 > 20)) ||
            (valorNota2 != null && (valorNota2 < 0 || valorNota2 > 20)) ||
            (valorNota3 != null && (valorNota3 < 0 || valorNota3 > 20))) {
            throw new IllegalArgumentException("Las notas deben estar entre 0 y 20.");
        }
        Usuario alumno = usuarioRepo.findById(idAlumno).orElseThrow();
        Curso curso = cursoRepo.findById(idCurso).orElseThrow();

        Nota nota = notaRepo.findAll().stream()
                .filter(n -> n.getAlumno() != null && n.getAlumno().getIdUsuario().equals(idAlumno)
                          && n.getCurso() != null && n.getCurso().getIdCurso().equals(idCurso))
                .findFirst()
                .orElse(new Nota());

        nota.setAlumno(alumno);
        nota.setCurso(curso);
        if (valorNota1 != null) nota.setNota1(valorNota1);
        if (valorNota2 != null) nota.setNota2(valorNota2);
        if (valorNota3 != null) nota.setNota3(valorNota3);

        notaRepo.save(nota);
    }
    // Promedia únicamente las notas que han sido calificadas (1, 2 o 3 notas) al presionar "Promediar"
    @Transactional
    public void promediarCalificacionesCurso(Integer idCurso, Integer idSeccion) {
        List<Usuario> alumnos = usuarioRepo.findEstudiantesBySeccion(idSeccion);
        List<Nota> notasCurso = notaRepo.findAll().stream()
                .filter(n -> n.getCurso() != null && n.getCurso().getIdCurso().equals(idCurso))
                .toList();

        for (Usuario alum : alumnos) {
            Nota reg = notasCurso.stream()
                    .filter(n -> n.getAlumno() != null && n.getAlumno().getIdUsuario().equals(alum.getIdUsuario()))
                    .findFirst()
                    .orElse(null);

            if (reg == null) continue;

            double suma = 0.0;
            int cantidad = 0;

            if (reg.getNota1() != null) { suma += reg.getNota1(); cantidad++; }
            if (reg.getNota2() != null) { suma += reg.getNota2(); cantidad++; }
            if (reg.getNota3() != null) { suma += reg.getNota3(); cantidad++; }

            if (cantidad > 0) {
                double prom = Math.round((suma / cantidad) * 100.0) / 100.0;
                reg.setNotaFinal(prom);
                notaRepo.save(reg);
            }
        }
    }

    // Devuelve los cursos de la sección del estudiante con Nota 1, Nota 2, Nota 3, Promedio e inasistencias
    public List<java.util.Map<String, Object>> listarCursosConNotasEstudiante(Integer idAlumno, Integer idSeccion) {
        List<Curso> cursosSeccion = listarCursosPorSeccionEstudiante(idSeccion);
        List<Nota> notasAlumno = listarNotasPorAlumno(idAlumno);
        List<Asistencia> asistenciasAlumno = listarAsistenciasPorAlumno(idAlumno);

        List<java.util.Map<String, Object>> resultado = new ArrayList<>();
        for (Curso c : cursosSeccion) {
            Nota regNota = notasAlumno.stream()
                    .filter(n -> n.getCurso() != null && n.getCurso().getIdCurso().equals(c.getIdCurso()))
                    .findFirst()
                    .orElse(null);

            long faltas = asistenciasAlumno.stream()
                    .filter(a -> a.getCurso() != null && a.getCurso().getIdCurso().equals(c.getIdCurso())
                              && "no-asistio".equalsIgnoreCase(a.getEstado()))
                    .count();

            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("idCurso", c.getIdCurso());
            item.put("codigoCurso", c.getCodigoCurso());
            item.put("nombreCurso", c.getNombreCurso());
            item.put("docente", c.getDocente() != null ? c.getDocente() : "Docente Asignado");
            item.put("nota1", (regNota != null && regNota.getNota1() != null) ? regNota.getNota1() : "-");
            item.put("nota2", (regNota != null && regNota.getNota2() != null) ? regNota.getNota2() : "-");
            item.put("nota3", (regNota != null && regNota.getNota3() != null) ? regNota.getNota3() : "-");
            item.put("notaFinal", (regNota != null && regNota.getNotaFinal() != null) ? regNota.getNotaFinal() : "Sin nota");
            item.put("inasistencias", faltas);
            resultado.add(item);
        }
        return resultado;
    }

    @Transactional
    public void guardarMaterialPdf(Integer idCurso, org.springframework.web.multipart.MultipartFile archivo) throws java.io.IOException {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un archivo PDF.");
        }
        String nombreOriginal = archivo.getOriginalFilename();
        if (nombreOriginal == null || !nombreOriginal.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Solo se permiten archivos en formato PDF (.pdf).");
        }

        Curso curso = cursoRepo.findById(idCurso).orElseThrow();

        java.nio.file.Path carpetaUploads = java.nio.file.Paths.get("uploads", "materiales");
        java.nio.file.Files.createDirectories(carpetaUploads);

        String nombreUnico = System.currentTimeMillis() + "_" + nombreOriginal.replaceAll("\\s+", "_");
        java.nio.file.Path rutaDestino = carpetaUploads.resolve(nombreUnico);
        java.nio.file.Files.copy(archivo.getInputStream(), rutaDestino, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        String fechaActual = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy - hh:mm a"));

        com.example.demo.modelo.MaterialCurso mat = new com.example.demo.modelo.MaterialCurso(
                curso, nombreOriginal, rutaDestino.toString(), fechaActual
        );
        materialRepo.save(mat);
    }

    public List<com.example.demo.modelo.MaterialCurso> listarMaterialesPorCurso(Integer idCurso) {
        return materialRepo.findByCursoIdCursoOrderByIdMaterialDesc(idCurso);
    }

    public List<com.example.demo.modelo.MaterialCurso> listarMaterialesPorSeccionEstudiante(Integer idSeccion) {
        List<Curso> cursosSec = listarCursosPorSeccionEstudiante(idSeccion);
        if (cursosSec.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<Integer> ids = cursosSec.stream().map(Curso::getIdCurso).toList();
        return materialRepo.findByCursoIdCursoInOrderByIdMaterialDesc(ids);
    }

    public com.example.demo.modelo.MaterialCurso buscarMaterialPorId(Integer idMaterial) {
        return materialRepo.findById(idMaterial).orElse(null);
    }
}