package com.example.demo.repositorio;

import com.example.demo.modelo.Nota;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Integer> {
    List<Nota> findByAlumnoIdUsuario(Integer idAlumno);
}
