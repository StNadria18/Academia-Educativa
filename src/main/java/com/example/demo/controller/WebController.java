package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.modelo.Curso;
import com.example.demo.modelo.Usuario;
import com.example.demo.servicio.CodigoQRService;
import com.example.demo.servicio.EmailService;
import com.example.demo.servicio.InstitucionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class WebController {

    private final InstitucionService service;
    private final EmailService emailService;
    private final CodigoQRService codigoQRService;

    public WebController(InstitucionService service, EmailService emailService,
                         CodigoQRService codigoQRService) {
        this.service = service;
        this.emailService = emailService;
        this.codigoQRService = codigoQRService;
    }

    // ==========================================
    // 1. PORTAL PÚBLICO E INSTITUCIONAL
    // ==========================================
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/nosotros")
    public String nosotros() {
        return "nosotros";
    }

    @GetMapping("/propuesta-educativa")
    public String propuesta() {
        return "propuesta-educativa";
    }

    @GetMapping("/sedes")
    public String sedes() {
        return "sedes";
    }

    @GetMapping("/menu")
    public String menu() {
        return "menu";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String email,
            @RequestParam String password,
            @RequestParam String role,
            HttpSession session,
            Model model) {
        Usuario auth = service.autenticar(email, password, role);
        if (auth == null) {
            model.addAttribute("error", "Credenciales incorrectas o usuario inactivo.");
            return "login";
        }
        session.setAttribute("usuarioLogueado", auth);

        return switch (auth.getRol().toLowerCase()) {
            case "administrador" -> "redirect:/admin";
            case "docente" -> "redirect:/docente/cursos";
            case "estudiante" -> "redirect:/estudiante";

            default -> "redirect:/";
        };
    }

    // ==========================================
    // 2. MÓDULO DEL ESTUDIANTE (RUTAS LATERALES)
    // ==========================================
    // Opción 1: Mis Cursos y Materiales Académicos
   @GetMapping("/estudiante")
    public String estudianteCursos(HttpSession session, Model model) {
        Usuario sesionAlum = (Usuario) session.getAttribute("usuarioLogueado");
        if (sesionAlum == null) return "redirect:/login";

        Usuario alum = service.buscarUsuarioPorId(sesionAlum.getIdUsuario());
        Integer idSec = (alum != null && alum.getSeccion() != null) ? alum.getSeccion().getIdSeccion() : null;

        model.addAttribute("usuario", alum);
        model.addAttribute("cursos", service.listarCursosConNotasEstudiante(alum.getIdUsuario(), idSec));
        model.addAttribute("materiales", service.listarMaterialesPorSeccionEstudiante(idSec));
        return "estudiante";
    }

    // Opción 2: Registro de Notas
   @GetMapping("/notas")
    public String estudianteNotas(HttpSession session, Model model) {
        Usuario sesionAlum = (Usuario) session.getAttribute("usuarioLogueado");
        if (sesionAlum == null) return "redirect:/login";

        Usuario alum = service.buscarUsuarioPorId(sesionAlum.getIdUsuario());
        Integer idSec = (alum != null && alum.getSeccion() != null) ? alum.getSeccion().getIdSeccion() : null;

        model.addAttribute("usuario", alum);
        model.addAttribute("cursos", service.listarCursosConNotasEstudiante(alum.getIdUsuario(), idSec));
        return "estudiante-notas";
    }

    // Generar QR con las notas (Nota 1, 2, 3 y Final) del estudiante
    @PostMapping("/notas/qr")
    public String generarQRNotas(HttpSession session, Model model) {
        Usuario sesionAlum = (Usuario) session.getAttribute("usuarioLogueado");
        if (sesionAlum == null) return "redirect:/login";

        Usuario alum = service.buscarUsuarioPorId(sesionAlum.getIdUsuario());
        if (alum == null) return "redirect:/login";

        Integer idSec = (alum.getSeccion() != null) ? alum.getSeccion().getIdSeccion() : null;
        String nombreSec = (alum.getSeccion() != null) ? alum.getSeccion().getNombreSeccion() : null;

        // Mismos datos que la tabla de "Mis Notas"
        List<java.util.Map<String, Object>> cursos =
                service.listarCursosConNotasEstudiante(alum.getIdUsuario(), idSec);

        String contenido = codigoQRService.generarTextoCalificaciones(alum, nombreSec, cursos);

        model.addAttribute("usuario", alum);
        model.addAttribute("cursos", cursos);
        model.addAttribute("qrBase64", codigoQRService.generarQRBase64(contenido));
        return "estudiante-notas";
    }

    // Opción 3: Horarios de Clases
   @GetMapping("/horarios")
    public String estudianteHorarios(HttpSession session, Model model) {
        Usuario sesionAlum = (Usuario) session.getAttribute("usuarioLogueado");
        if (sesionAlum == null) return "redirect:/login";

        Usuario alum = service.buscarUsuarioPorId(sesionAlum.getIdUsuario());
        Integer idSec = (alum != null && alum.getSeccion() != null) ? alum.getSeccion().getIdSeccion() : null;

        model.addAttribute("usuario", alum);
        model.addAttribute("cursos", service.listarCursosPorSeccionEstudiante(idSec));
        return "estudiante-horario";
    }

    // Opción 4: Asistencias
    // Opción 4: Asistencias en tiempo real desde MySQL
    @GetMapping("/asistencia")
    public String estudianteAsistencia(HttpSession session, Model model) {
        Usuario sesionAlum = (Usuario) session.getAttribute("usuarioLogueado");
        if (sesionAlum == null) {
            return "redirect:/login";
        }
        Usuario alum = service.buscarUsuarioPorId(sesionAlum.getIdUsuario());
        model.addAttribute("usuario", alum != null ? alum : sesionAlum);
        model.addAttribute("asistencias", service.listarAsistenciasPorAlumno(sesionAlum.getIdUsuario()));
        return "estudiante-asistencias";
    }

    // Opción 5: Simulador de Promedio
    @GetMapping("/promedio")
    public String estudiantePromedio(@RequestParam(required = false) Double nota1,
            @RequestParam(required = false) Double nota2,
            @RequestParam(required = false) Double nota3,
            HttpSession session,
            Model model) {
        Usuario alum = (Usuario) session.getAttribute("usuarioLogueado");
        model.addAttribute("usuario", alum);

        if (nota1 != null && nota2 != null && nota3 != null) {
            double resultado = (nota1 + nota2 + nota3) / 3.0;
            resultado = Math.round(resultado * 100.0) / 100.0;
            model.addAttribute("resultado", resultado);
            model.addAttribute("estado", resultado >= 11.0 ? "APROBADO" : "DESAPROBADO");
        }
        return "estudiante-promedio";
    }

   // Opción 6: Mi Perfil Personal
    @GetMapping("/perfil")
    public String estudiantePerfil(HttpSession session, Model model) {
        Usuario alum = (Usuario) session.getAttribute("usuarioLogueado");
        if (alum == null) {
            return "redirect:/login";
        }
        // Recargamos el usuario actualizado desde MySQL para evitar LazyInitializationException
        Usuario usuarioActualizado = service.buscarUsuarioPorId(alum.getIdUsuario());
        model.addAttribute("usuario", usuarioActualizado != null ? usuarioActualizado : alum);
        return "estudiante-perfil";
    }

    // ==========================================
    // 7. MENSAJES DEL ESTUDIANTE
    // ==========================================
    @GetMapping("/mensajes")
    public String estudianteMensajes(HttpSession session, Model model) {

        Usuario alum = (Usuario) session.getAttribute("usuarioLogueado");

        if (alum == null || !"estudiante".equalsIgnoreCase(alum.getRol())) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", alum);

        return "estudiante-mensajes";
    }

    // 3. MÓDULO DEL DOCENTE (RUTAS LATERALES)
    @GetMapping("/docente")
    public String docenteDefault() {
        return "redirect:/docente/cursos";
    }

    // 1. Docente - Cursos y Materiales
    @GetMapping("/docente/cursos")
    public String docenteCursos(@RequestParam(required = false) Integer idCurso,
                                HttpSession session,
                                Model model) {
        Usuario doc = (Usuario) session.getAttribute("usuarioLogueado");
        if (doc == null) return "redirect:/login";

        List<Curso> cursosDoc = service.obtenerCursosPorDocente(doc.getIdUsuario());
        model.addAttribute("usuario", doc);
        model.addAttribute("cursos", cursosDoc);

        Integer cursoActivoId = idCurso;
        if (cursoActivoId == null && !cursosDoc.isEmpty()) {
            cursoActivoId = cursosDoc.get(0).getIdCurso();
        }

        if (cursoActivoId != null) {
            Integer finalId = cursoActivoId;
            Curso cursoSel = cursosDoc.stream()
                    .filter(c -> c.getIdCurso().equals(finalId))
                    .findFirst()
                    .orElse(null);
            model.addAttribute("cursoSeleccionado", cursoSel);
            model.addAttribute("materiales", service.listarMaterialesPorCurso(cursoActivoId));
        } else {
            model.addAttribute("materiales", java.util.Collections.emptyList());
        }

        return "docente-cursos";
    }


    @PostMapping("/docente/cursos/subir-pdf")
    public String subirPdfCurso(@RequestParam Integer idCurso,
                                @RequestParam("archivoPdf") org.springframework.web.multipart.MultipartFile archivoPdf,
                                HttpSession session,
                                RedirectAttributes attr) {
        Usuario doc = (Usuario) session.getAttribute("usuarioLogueado");
        if (doc == null) return "redirect:/login";

        try {
            service.guardarMaterialPdf(idCurso, archivoPdf);
            attr.addFlashAttribute("success", "Archivo PDF agregado correctamente al curso.");
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Error al subir archivo: " + e.getMessage());
        }
        return "redirect:/docente/cursos?idCurso=" + idCurso;
    }

    @GetMapping("/materiales/descargar/{idMaterial}")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> descargarMaterial(
            @PathVariable Integer idMaterial) {
        try {
            com.example.demo.modelo.MaterialCurso mat = service.buscarMaterialPorId(idMaterial);
            if (mat == null) {
                return org.springframework.http.ResponseEntity.notFound().build();
            }
            java.nio.file.Path ruta = java.nio.file.Paths.get(mat.getRutaArchivo());
            org.springframework.core.io.Resource recurso = new org.springframework.core.io.UrlResource(ruta.toUri());

            if (!recurso.exists() || !recurso.isReadable()) {
                return org.springframework.http.ResponseEntity.notFound().build();
            }

            return org.springframework.http.ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + mat.getNombreArchivo() + "\"")
                    .body(recurso);
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.internalServerError().build();
        }
    }

   // ==========================================
    // DOCENTE - ASISTENCIAS EN TIEMPO REAL
    // ==========================================
    @GetMapping("/docente/asistencias")
    public String docenteAsistencias(@RequestParam(required = false) String fecha,
                                     @RequestParam(required = false, defaultValue = "todos") String estado,
                                     HttpSession session,
                                     Model model) {
        Usuario sesionDoc = (Usuario) session.getAttribute("usuarioLogueado");
        if (sesionDoc == null) return "redirect:/login";

        Usuario doc = service.buscarUsuarioPorId(sesionDoc.getIdUsuario());
        LocalDate fechaSeleccionada = (fecha == null || fecha.isBlank())
                ? LocalDate.now()
                : LocalDate.parse(fecha);

        model.addAttribute("usuario", doc);
        model.addAttribute("fechaSeleccionada", fechaSeleccionada);
        model.addAttribute("estadoActual", estado);

        if (doc != null && doc.getSeccion() != null) {
            List<com.example.demo.dto.RegistroDocenteDTO> lista =
                    service.listarAlumnosAsistenciaPorFecha(doc.getSeccion().getIdSeccion(), fechaSeleccionada);

            if ("asistio".equalsIgnoreCase(estado)) {
                lista = lista.stream().filter(a -> "asistio".equalsIgnoreCase(a.getEstado())).toList();
            } else if ("no-asistio".equalsIgnoreCase(estado)) {
                lista = lista.stream().filter(a -> "no-asistio".equalsIgnoreCase(a.getEstado())).toList();
            }
            model.addAttribute("asistencias", lista);
        } else {
            model.addAttribute("asistencias", java.util.Collections.emptyList());
            model.addAttribute("error", "El docente no tiene una sección asignada.");
        }

        return "docente-asistencias";
    }

    @PostMapping("/docente/asistencias/actualizar")
    public String docenteActualizarAsistencia(@RequestParam Integer idAlumno,
                                              @RequestParam String estado,
                                              @RequestParam(required = false) String fecha,
                                              HttpSession session,
                                              RedirectAttributes attr) {
        Usuario doc = (Usuario) session.getAttribute("usuarioLogueado");
        if (doc == null) return "redirect:/login";

        try {
            LocalDate fechaSeleccionada = (fecha == null || fecha.isBlank())
                    ? LocalDate.now()
                    : LocalDate.parse(fecha);

            service.guardarAsistenciaDocente(idAlumno, doc.getIdUsuario(), fechaSeleccionada, estado);
            attr.addFlashAttribute("success", "Asistencia actualizada correctamente.");
            return "redirect:/docente/asistencias?fecha=" + fechaSeleccionada;
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Error al guardar asistencia: " + e.getMessage());
            return "redirect:/docente/asistencias";
        }
    }

    // ==========================================
    // 3. DOCENTE - CALIFICACIONES (CORREGIDO)
    // ==========================================
    @GetMapping("/docente/calificaciones")
    public String docenteCalificaciones(@RequestParam(required = false) Integer idCurso,
                                        HttpSession session,
                                        Model model) {
        Usuario doc = (Usuario) session.getAttribute("usuarioLogueado");
        if (doc == null) return "redirect:/login";

        model.addAttribute("usuario", doc);
        List<Curso> cursos = service.obtenerCursosPorDocente(doc.getIdUsuario());
        model.addAttribute("cursos", cursos);

        if (cursos.isEmpty() || doc.getSeccion() == null) {
            model.addAttribute("error", "El docente no tiene cursos o sección asignada.");
            model.addAttribute("calificaciones", java.util.Collections.emptyList());
            return "docente-calificaciones";
        }

        Integer cursoSolicitado = idCurso;
        if (cursoSolicitado == null || cursos.stream().noneMatch(c -> c.getIdCurso().equals(cursoSolicitado))) {
            idCurso = cursos.get(0).getIdCurso();
        }

        model.addAttribute("idCursoSeleccionado", idCurso);
        model.addAttribute("idDocente", doc.getIdUsuario());
        model.addAttribute("calificaciones",
                service.listarCalificacionesPorCurso(idCurso, doc.getSeccion().getIdSeccion()));

        return "docente-calificaciones";
    }

   @PostMapping("/docente/calificaciones/guardar")
    public String guardarCalificaciones(@RequestParam Integer idCurso,
                                        @RequestParam(defaultValue = "agregar") String accion,
                                        @RequestParam(required = false) List<Integer> idsAlumnos,
                                        @RequestParam(required = false) List<String> notas1,
                                        @RequestParam(required = false) List<String> notas2,
                                        @RequestParam(required = false) List<String> notas3,
                                        HttpSession session) {
        try {
            if (idsAlumnos != null) {
                for (int i = 0; i < idsAlumnos.size(); i++) {
                    String t1 = (notas1 != null && i < notas1.size()) ? notas1.get(i).trim() : "";
                    String t2 = (notas2 != null && i < notas2.size()) ? notas2.get(i).trim() : "";
                    String t3 = (notas3 != null && i < notas3.size()) ? notas3.get(i).trim() : "";

                    if (!t1.isEmpty() || !t2.isEmpty() || !t3.isEmpty()) {
                        Double n1 = t1.isEmpty() ? null : Double.parseDouble(t1);
                        Double n2 = t2.isEmpty() ? null : Double.parseDouble(t2);
                        Double n3 = t3.isEmpty() ? null : Double.parseDouble(t3);
                        service.guardarCalificacionDocente(idsAlumnos.get(i), idCurso, n1, n2, n3);
                    }
                }
            }

            if ("promediar".equalsIgnoreCase(accion)) {
                Usuario sesionDoc = (Usuario) session.getAttribute("usuarioLogueado");
                Usuario doc = (sesionDoc != null) ? service.buscarUsuarioPorId(sesionDoc.getIdUsuario()) : null;
                Integer idSeccion = (doc != null && doc.getSeccion() != null) ? doc.getSeccion().getIdSeccion() : null;

                service.promediarCalificacionesCurso(idCurso, idSeccion);
                return "redirect:/docente/calificaciones?idCurso=" + idCurso + "&promediado=true";
            }

            return "redirect:/docente/calificaciones?idCurso=" + idCurso + "&guardado=true";

        } catch (Exception e) {
            return "redirect:/docente/calificaciones?idCurso=" + idCurso
                    + "&error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    // 4. Docente - Mensajes
    // ==========================================
    // MENSAJES DEL DOCENTE
    // ==========================================
    @GetMapping("/docente/mensajes")
    public String docenteMensajes(HttpSession session, Model model) {

        Usuario docente = (Usuario) session.getAttribute("usuarioLogueado");

        if (docente == null || !"docente".equalsIgnoreCase(docente.getRol())) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", docente);

        return "docente-mensajes";
    }

    // Cascada 2 (Docente): Curso -> Historial Asistencias
    @GetMapping("/docente/consulta-asistencias")
    public String cascadaAsistenciasDocente(@RequestParam(required = false) Integer idCurso,
            HttpSession session, Model model) {
        Usuario docente = (Usuario) session.getAttribute("usuarioLogueado");
        if (docente == null)
            return "redirect:/login";

        List<Curso> cursos = service.obtenerCursosPorDocente(docente.getIdUsuario());
        model.addAttribute("cursos", cursos);
        model.addAttribute("idCursoSeleccionado", idCurso);

        if (idCurso != null) {
            model.addAttribute("asistencias", service.listarAsistenciasPorCurso(idCurso));
        }
        return "consulta-cascada-curso";
    }

    // ==========================================
    // 4. MÓDULO ADMINISTRADOR Y REPORTES
    // ==========================================
    @GetMapping("/admin")
    public String panelAdmin(@RequestParam(required = false) String buscar,
            @RequestParam(required = false) Integer codVer,
            Model model) {
        model.addAttribute("usuarios", service.buscarUsuarios(buscar));
        model.addAttribute("secciones", service.listarSecciones());
        model.addAttribute("buscar", buscar);

        if (codVer != null) {
            model.addAttribute("usuarioSeleccionado", service.buscarUsuarioPorId(codVer));
        }
        return "admin";
    }

    @PostMapping("/admin/usuarios/guardar")
    public String registrarUsuario(@RequestParam String dni,
                                   @RequestParam String nombre,
                                   @RequestParam String telefono,
                                   @RequestParam String correo,
                                   @RequestParam String contrasena,
                                   @RequestParam String rol,
                                   @RequestParam(required = false) Integer idSeccion,
                                   @RequestParam(required = false) List<String> cursosSeleccionados,
                                   RedirectAttributes attr) {

        String resultado = service.registrarUsuarioCompleto(
                dni.trim(), nombre.trim(), telefono.trim(), correo.trim(), contrasena,
                rol, idSeccion, cursosSeleccionados, emailService);

        if ("ERROR_DNI_DUPLICADO".equals(resultado)) {
            attr.addFlashAttribute("error", "El DNI ingresado ya se encuentra registrado.");
        } else if ("ERROR_CORREO_DUPLICADO".equals(resultado)) {
            attr.addFlashAttribute("error", "El correo institucional ya está en uso.");
        } else if ("ERROR_DOCENTE_DUPLICADO".equals(resultado)) {
            attr.addFlashAttribute("error", "Ya existe un docente asignado a esa sección.");
        } else if ("ERROR_SIN_CURSOS".equals(resultado)) {
            attr.addFlashAttribute("error", "Debes seleccionar al menos un curso para el docente.");
        } else if ("OK_CON_CORREO".equals(resultado)) {
            attr.addFlashAttribute("success", "Usuario registrado correctamente y credenciales enviadas a su correo.");
        } else {
            attr.addFlashAttribute("success", "Usuario registrado en MySQL.");
        }
        return "redirect:/admin";
    }
    
    
    @GetMapping("/admin/usuarios/estado/{id}")
    public String cambiarEstado(@PathVariable Integer id) {
        service.alternarEstado(id);
        return "redirect:/admin";
    }

   @GetMapping("/admin/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Integer id, RedirectAttributes attr) {
        try {
            boolean correoEnviado = service.eliminarUsuario(id, emailService);
            if (correoEnviado) {
                attr.addFlashAttribute("success", "Usuario eliminado correctamente y se le envió el correo de agradecimiento.");
            } else {
                attr.addFlashAttribute("success", "Usuario eliminado correctamente de la base de datos.");
            }
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            attr.addFlashAttribute("error", "No se puede eliminar este usuario porque tiene registros asociados.");
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Ocurrió un error al intentar eliminar el usuario.");
        }
        return "redirect:/admin";
    }

    @GetMapping("/admin/reporte-alumnos")
    public String reporteAlumnosDTO(Model model) {
        model.addAttribute("alumnosDTO", service.listarAlumnosDTO());
        return "admin-reporte-dto";
    }

    @GetMapping("/admin/consulta-cascada")
    public String consultaCascada(@RequestParam(required = false) Integer idSeccion, Model model) {
        model.addAttribute("secciones", service.listarSecciones());
        model.addAttribute("idSeccionSeleccionada", idSeccion);

        if (idSeccion != null) {
            model.addAttribute("alumnos", service.obtenerAlumnosPorSeccion(idSeccion));
        }
        return "consulta-cascada-seccion";
    }

    @GetMapping("/graficos/barras")
    public String graficosBarras(Model model) {
        model.addAttribute("cursos", service.listarCursosEstudiante());
        return "graficos-barras";
    }

    @GetMapping("/graficos/circulo")
    public String graficosCirculo(Model model) {
        model.addAttribute("estudiantes", service.contarUsuariosPorRol("Estudiante"));
        model.addAttribute("docentes", service.contarUsuariosPorRol("Docente"));
        model.addAttribute("admins", service.contarUsuariosPorRol("Administrador"));
        model.addAttribute("asistieron", service.contarAsistencias("asistio"));
        model.addAttribute("faltaron", service.contarAsistencias("no-asistio"));
        return "graficos-circulo";
    }

    @GetMapping("/recover")
    public String vistaRecuperar() {
        return "recover";
    }

    @PostMapping("/recover")
    public String procesarRecuperar(@RequestParam String correo, Model model) {
        try {
            String token = service.generarTokenRecuperacion(correo, emailService);
            if (token == null) {
                model.addAttribute("error", "No existe una cuenta registrada con ese correo.");
                return "recover";
            }
            model.addAttribute("success", "Se envió un código de recuperación a tu correo.");
            model.addAttribute("correoEnviado", correo);
            model.addAttribute("tokenDemo", token);
            return "recover-result";
        } catch (Exception e) {
            model.addAttribute("error", "Error al enviar correo SMTP: " + e.getMessage());
            return "recover";
        }
    }

    @GetMapping("/reset")
    public String vistaRestablecer(@RequestParam String token, Model model) {
        Usuario u = service.validarToken(token);
        if (u == null) {
            model.addAttribute("error", "El código ingresado es inválido o ya expiró (5 minutos).");
            return "recover";
        }
        model.addAttribute("token", token);
        return "reset";
    }

    @PostMapping("/reset")
    public String guardarNuevaClave(@RequestParam String token,
                                    @RequestParam String nuevaClave,
                                    RedirectAttributes attr) {
        if (service.restablecerContrasena(token, nuevaClave)) {
            attr.addFlashAttribute("success", "Contraseña actualizada correctamente. Inicia sesión con tu nueva clave.");
            return "redirect:/login";
        }
        attr.addFlashAttribute("error", "El token expiró o no es válido.");
        return "redirect:/recover";
    }

}