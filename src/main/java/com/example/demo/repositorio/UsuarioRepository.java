
package com.example.demo.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.dto.AlumnoDetalleDTO;
import com.example.demo.modelo.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
        // Agrega estas dos líneas (y conserva las que ya tenías)
    boolean existsByDni(String dni);
    boolean existsByCorreo(String correo);

    // Buscar usuario para inicio de sesión
    Optional<Usuario> findByCorreoAndContrasenaAndRolAndEstado(
            String correo,
            String contrasena,
            String rol,
            String estado);
            

    // Buscar por rol
    List<Usuario> findByRol(String rol);

    // ==========================================
    // CONSULTA DE USUARIOS POR DTO
    // ==========================================

    @Query("""
        SELECT new com.example.demo.dto.AlumnoDetalleDTO(
            u.codigo,
            u.nombre,
            u.correo,
            COALESCE(s.nombreSeccion, 'Sin Asignar'),
            u.estado
        )
        FROM Usuario u
        LEFT JOIN u.seccion s
        WHERE u.rol = :rol
    """)
    List<AlumnoDetalleDTO> listarUsuariosPorRolDTO(
            @Param("rol") String rol);

    // ==========================================
    // ESTUDIANTES DE UNA SECCIÓN
    // ==========================================

    @Query("""
        SELECT u FROM Usuario u
        WHERE u.rol = 'Estudiante'
          AND u.seccion.idSeccion = :idSeccion
    """)
    List<Usuario> findEstudiantesBySeccion(
            @Param("idSeccion") Integer idSeccion);

    // Validar asignación de docente a sección
    boolean existsByRolAndSeccionIdSeccion(
            String rol,
            Integer idSeccion);

    // Búsqueda por nombre o rol
    List<Usuario>
    findByNombreContainingIgnoreCaseOrRolContainingIgnoreCase(
            String nombre,
            String rol);

    // ==========================================
    // CONTACTOS PARA MENSAJERÍA
    // ==========================================

    // Compañeros activos de la sección
    @Query("""
        SELECT u FROM Usuario u
        WHERE u.rol = 'Estudiante'
          AND u.estado = 'ACTIVO'
          AND u.seccion.idSeccion = :idSeccion
          AND u.idUsuario <> :idUsuarioActual
        ORDER BY u.nombre ASC
    """)
    List<Usuario> buscarCompanerosActivos(
            @Param("idSeccion") Integer idSeccion,
            @Param("idUsuarioActual") Integer idUsuarioActual);

    // Docentes activos
    @Query("""
        SELECT u FROM Usuario u
        WHERE u.rol = 'Docente'
          AND u.estado = 'ACTIVO'
        ORDER BY u.nombre ASC
    """)
    List<Usuario> buscarDocentesActivos();

    // Estudiantes activos de una sección
    @Query("""
        SELECT u FROM Usuario u
        WHERE u.rol = 'Estudiante'
          AND u.estado = 'ACTIVO'
          AND u.seccion.idSeccion = :idSeccion
        ORDER BY u.nombre ASC
    """)
    List<Usuario> buscarEstudiantesActivosPorSeccion(
            @Param("idSeccion") Integer idSeccion);
}
