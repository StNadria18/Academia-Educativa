package com.example.demo.repositorio;

import com.example.demo.modelo.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CursoRepository extends JpaRepository<Curso, Integer> {
    List<Curso> findByDocenteIdUsuario(Integer idDocente);
}