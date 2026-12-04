package com.example.demo.repositorio;

import com.example.demo.modelo.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {
    List<Asistencia> findByCursoIdCurso(Integer idCurso);
    List<Asistencia> findByAlumnoIdUsuario(Integer idAlumno);
}
