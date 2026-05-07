package com.example.practicando_2.Repository;

import com.example.practicando_2.Entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Solo necesitas findAll() para cargar el <select> del formulario
// ADAPTAR: cambiar Curso por la entidad padre del lab

@Repository
public interface CursoRepository extends JpaRepository<Curso, Integer> {
}
