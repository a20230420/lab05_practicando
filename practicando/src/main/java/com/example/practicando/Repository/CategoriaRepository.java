package com.example.practicando.Repository;

import com.example.practicando.Entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * REPOSITORIO DE ENTIDAD PADRE (Categorias, Equipos, etc.)
 *
 * Métodos heredados de JpaRepository:
 *   findAll(), findById(), save(), deleteById(), count(), existsById()
 *
 * ── PARA ADAPTAR: cambiar Categoria por la entidad padre del lab ──
 */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    // Buscar por área/tipo (ej: todos los equipos de "Backend")
    List<Categoria> findByArea(String area);

    // Buscar por nombre exacto (útil para validar duplicados)
    boolean existsByNombre(String nombre);
}
