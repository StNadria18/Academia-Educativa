package com.example.demo.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.modelo.MaterialCurso;
public interface MaterialCursoRepository extends JpaRepository<MaterialCurso, Integer> {
    List<MaterialCurso> findByCursoIdCursoOrderByIdMaterialDesc(Integer idCurso);
    List<MaterialCurso> findByCursoIdCursoInOrderByIdMaterialDesc(List<Integer> idsCursos);
}
